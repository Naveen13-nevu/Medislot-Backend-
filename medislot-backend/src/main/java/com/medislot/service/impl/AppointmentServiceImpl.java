package com.medislot.service.impl;

import com.medislot.dto.request.AppointmentRequest;
import com.medislot.dto.request.AppointmentStatusUpdateRequest;
import com.medislot.dto.response.AppointmentResponse;
import com.medislot.dto.response.DashboardStatsResponse;
import com.medislot.entity.Appointment;
import com.medislot.entity.AppointmentSlot;
import com.medislot.entity.AppointmentStatus;
import com.medislot.entity.Doctor;
import com.medislot.entity.Role;
import com.medislot.entity.SlotStatus;
import com.medislot.entity.User;
import com.medislot.exception.AppointmentAlreadyCancelledException;
import com.medislot.exception.BadRequestException;
import com.medislot.exception.ForbiddenException;
import com.medislot.exception.ResourceNotFoundException;
import com.medislot.exception.SlotAlreadyBookedException;
import com.medislot.repository.AppointmentRepository;
import com.medislot.repository.AppointmentSlotRepository;
import com.medislot.repository.DoctorRepository;
import com.medislot.repository.UserRepository;
import com.medislot.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentSlotRepository slotRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;

    @Override
    public AppointmentResponse book(String patientId, AppointmentRequest request) {
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + request.getDoctorId()));

        AppointmentSlot slot = slotRepository.findById(request.getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found with id: " + request.getSlotId()));

        if (!slot.getDoctorId().equals(doctor.getId())) {
            throw new BadRequestException("Slot does not belong to the selected doctor");
        }

        LocalDateTime slotDateTime = LocalDateTime.of(slot.getDate(), slot.getStartTime());
        if (slotDateTime.isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Cannot book a slot in the past");
        }

        // Atomically flip the slot from AVAILABLE -> BOOKED to prevent concurrent double-booking.
        // Only one concurrent request can successfully match+modify an AVAILABLE slot.
        Query query = new Query(Criteria.where("_id").is(slot.getId()).and("status").is(SlotStatus.AVAILABLE));
        Update update = new Update().set("status", SlotStatus.BOOKED);
        AppointmentSlot updatedSlot = mongoTemplate.findAndModify(query, update, AppointmentSlot.class);

        if (updatedSlot == null) {
            throw new SlotAlreadyBookedException("This slot is no longer available");
        }

        Appointment appointment = Appointment.builder()
                .patientId(patientId)
                .doctorId(doctor.getId())
                .slotId(slot.getId())
                .appointmentDate(slot.getDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .reason(request.getReason())
                .status(AppointmentStatus.BOOKED)
                .build();

        appointment = appointmentRepository.save(appointment);

        return toResponse(appointment);
    }

    @Override
    public List<AppointmentResponse> getMyAppointments(String patientId) {
        return appointmentRepository.findByPatientId(patientId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AppointmentResponse getById(String id, String requestingUserId, String requestingUserRole) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
        assertCanAccess(appointment, requestingUserId, requestingUserRole);
        return toResponse(appointment);
    }

    @Override
    public List<AppointmentResponse> getForDoctor(String doctorId, String requestingUserId, String requestingUserRole) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));

        if (!"ADMIN".equals(requestingUserRole) && !doctor.getUserId().equals(requestingUserId)) {
            throw new ForbiddenException("You are not permitted to view these appointments");
        }

        return appointmentRepository.findByDoctorId(doctorId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AppointmentResponse updateStatus(String id, String requestingUserId, String requestingUserRole, AppointmentStatusUpdateRequest request) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        Doctor doctor = doctorRepository.findById(appointment.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));

        boolean isAdmin = "ADMIN".equals(requestingUserRole);
        boolean isOwningDoctor = doctor.getUserId().equals(requestingUserId);

        if (!isAdmin && !isOwningDoctor) {
            throw new ForbiddenException("Only the treating doctor or an admin can update this appointment");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED || appointment.getStatus() == AppointmentStatus.REJECTED) {
            throw new AppointmentAlreadyCancelledException("This appointment is already " + appointment.getStatus().name().toLowerCase());
        }

        AppointmentStatus newStatus = request.getStatus();

        if (newStatus == AppointmentStatus.REJECTED || newStatus == AppointmentStatus.CANCELLED) {
            releaseSlot(appointment.getSlotId());
        }

        appointment.setStatus(newStatus);
        if (request.getNotes() != null) {
            appointment.setNotes(request.getNotes());
        }

        appointment = appointmentRepository.save(appointment);
        return toResponse(appointment);
    }

    @Override
    public AppointmentResponse cancel(String id, String requestingUserId, String requestingUserRole) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        boolean isAdmin = "ADMIN".equals(requestingUserRole);
        boolean isOwningPatient = appointment.getPatientId().equals(requestingUserId);

        if (!isAdmin && !isOwningPatient) {
            throw new ForbiddenException("You can only cancel your own appointments");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new AppointmentAlreadyCancelledException("This appointment is already cancelled");
        }
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BadRequestException("Cannot cancel a completed appointment");
        }

        releaseSlot(appointment.getSlotId());

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment = appointmentRepository.save(appointment);
        return toResponse(appointment);
    }

    @Override
    public DashboardStatsResponse getPatientStats(String patientId) {
        List<Appointment> all = appointmentRepository.findByPatientId(patientId);
        LocalDate today = LocalDate.now();

        long upcoming = all.stream().filter(a ->
                (a.getStatus() == AppointmentStatus.BOOKED || a.getStatus() == AppointmentStatus.CONFIRMED)
                        && !a.getAppointmentDate().isBefore(today)).count();
        long completed = all.stream().filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count();
        long cancelled = all.stream().filter(a -> a.getStatus() == AppointmentStatus.CANCELLED || a.getStatus() == AppointmentStatus.REJECTED).count();

        return DashboardStatsResponse.builder()
                .totalCount(all.size())
                .upcomingCount(upcoming)
                .completedCount(completed)
                .cancelledCount(cancelled)
                .build();
    }

    @Override
    public DashboardStatsResponse getDoctorStats(String doctorId) {
        List<Appointment> all = appointmentRepository.findByDoctorId(doctorId);
        LocalDate today = LocalDate.now();

        long todaysCount = all.stream().filter(a -> a.getAppointmentDate().isEqual(today)
                && a.getStatus() != AppointmentStatus.CANCELLED && a.getStatus() != AppointmentStatus.REJECTED).count();
        long upcoming = all.stream().filter(a ->
                (a.getStatus() == AppointmentStatus.BOOKED || a.getStatus() == AppointmentStatus.CONFIRMED)
                        && !a.getAppointmentDate().isBefore(today)).count();
        long completed = all.stream().filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count();
        long pending = all.stream().filter(a -> a.getStatus() == AppointmentStatus.BOOKED).count();

        return DashboardStatsResponse.builder()
                .totalCount(all.size())
                .todaysAppointments(todaysCount)
                .upcomingCount(upcoming)
                .completedCount(completed)
                .pendingCount(pending)
                .build();
    }

    @Override
    public List<AppointmentResponse> getAllForAdmin(String status, String doctorId, String patientId) {
        List<Appointment> all = appointmentRepository.findAll();

        return all.stream()
                .filter(a -> status == null || status.isBlank() || a.getStatus().name().equalsIgnoreCase(status))
                .filter(a -> doctorId == null || doctorId.isBlank() || a.getDoctorId().equals(doctorId))
                .filter(a -> patientId == null || patientId.isBlank() || a.getPatientId().equals(patientId))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private void releaseSlot(String slotId) {
        slotRepository.findById(slotId).ifPresent(slot -> {
            slot.setStatus(SlotStatus.AVAILABLE);
            slotRepository.save(slot);
        });
    }

    private void assertCanAccess(Appointment appointment, String requestingUserId, String requestingUserRole) {
        if ("ADMIN".equals(requestingUserRole)) {
            return;
        }
        if ("PATIENT".equals(requestingUserRole) && appointment.getPatientId().equals(requestingUserId)) {
            return;
        }
        if ("DOCTOR".equals(requestingUserRole)) {
            Doctor doctor = doctorRepository.findById(appointment.getDoctorId()).orElse(null);
            if (doctor != null && doctor.getUserId().equals(requestingUserId)) {
                return;
            }
        }
        throw new ForbiddenException("You are not permitted to view this appointment");
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        String patientName = userRepository.findById(appointment.getPatientId())
                .map(u -> u.getFirstName() + " " + u.getLastName())
                .orElse("Unknown Patient");

        Doctor doctor = doctorRepository.findById(appointment.getDoctorId()).orElse(null);

        return AppointmentResponse.builder()
                .id(appointment.getId())
                .patientId(appointment.getPatientId())
                .patientName(patientName)
                .doctorId(appointment.getDoctorId())
                .doctorName(doctor != null ? doctor.getName() : "Unknown Doctor")
                .specializationName(doctor != null ? doctor.getSpecializationName() : null)
                .slotId(appointment.getSlotId())
                .appointmentDate(appointment.getAppointmentDate())
                .startTime(appointment.getStartTime())
                .endTime(appointment.getEndTime())
                .reason(appointment.getReason())
                .status(appointment.getStatus())
                .notes(appointment.getNotes())
                .consultationFee(doctor != null ? doctor.getConsultationFee() : null)
                .createdAt(appointment.getCreatedAt())
                .build();
    }
}
