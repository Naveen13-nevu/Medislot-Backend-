package com.medislot.service.impl;

import com.medislot.dto.request.SlotRequest;
import com.medislot.dto.request.SlotStatusUpdateRequest;
import com.medislot.dto.response.SlotResponse;
import com.medislot.entity.AppointmentSlot;
import com.medislot.entity.Doctor;
import com.medislot.entity.Role;
import com.medislot.entity.SlotStatus;
import com.medislot.exception.BadRequestException;
import com.medislot.exception.ForbiddenException;
import com.medislot.exception.ResourceNotFoundException;
import com.medislot.repository.AppointmentSlotRepository;
import com.medislot.repository.DoctorRepository;
import com.medislot.repository.UserRepository;
import com.medislot.service.SlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SlotServiceImpl implements SlotService {

    private final AppointmentSlotRepository slotRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    @Override
    public List<SlotResponse> getSlotsForDoctor(String doctorId) {
        Doctor doctor = getDoctorOrThrow(doctorId);
        return slotRepository.findByDoctorId(doctorId).stream()
                .map(slot -> toResponse(slot, doctor))
                .collect(Collectors.toList());
    }

    @Override
    public List<SlotResponse> getAvailableSlotsForDoctor(String doctorId) {
        Doctor doctor = getDoctorOrThrow(doctorId);
        LocalDate today = LocalDate.now();
        return slotRepository.findByDoctorIdAndStatus(doctorId, SlotStatus.AVAILABLE).stream()
                .filter(slot -> !slot.getDate().isBefore(today))
                .map(slot -> toResponse(slot, doctor))
                .collect(Collectors.toList());
    }

    @Override
    public SlotResponse createSlot(String doctorId, String requestingUserId, SlotRequest request) {
        Doctor doctor = getDoctorOrThrow(doctorId);
        assertDoctorOwnership(doctor, requestingUserId);

        if (request.getDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Slot date cannot be in the past");
        }
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new BadRequestException("End time must be after start time");
        }
        if (request.getDate().isEqual(LocalDate.now()) && request.getStartTime().isBefore(LocalDateTime.now().toLocalTime())) {
            throw new BadRequestException("Slot start time cannot be in the past");
        }

        AppointmentSlot slot = AppointmentSlot.builder()
                .doctorId(doctorId)
                .date(request.getDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(SlotStatus.AVAILABLE)
                .build();

        slot = slotRepository.save(slot);
        return toResponse(slot, doctor);
    }

    @Override
    public SlotResponse updateSlotStatus(String slotId, String requestingUserId, SlotStatusUpdateRequest request) {
        AppointmentSlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found with id: " + slotId));
        Doctor doctor = getDoctorOrThrow(slot.getDoctorId());
        assertDoctorOwnership(doctor, requestingUserId);

        if (slot.getStatus() == SlotStatus.BOOKED && request.getStatus() != SlotStatus.BOOKED) {
            throw new BadRequestException("Cannot change status of a booked slot directly; cancel the appointment instead");
        }

        slot.setStatus(request.getStatus());
        slot = slotRepository.save(slot);
        return toResponse(slot, doctor);
    }

    @Override
    public void deleteSlot(String slotId, String requestingUserId) {
        AppointmentSlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found with id: " + slotId));
        Doctor doctor = getDoctorOrThrow(slot.getDoctorId());
        assertDoctorOwnership(doctor, requestingUserId);

        if (slot.getStatus() == SlotStatus.BOOKED) {
            throw new BadRequestException("Cannot delete a booked slot; cancel the appointment first");
        }

        slotRepository.delete(slot);
    }

    private Doctor getDoctorOrThrow(String doctorId) {
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));
    }

    private void assertDoctorOwnership(Doctor doctor, String requestingUserId) {
        boolean isAdmin = userRepository.findById(requestingUserId)
                .map(u -> u.getRole() == Role.ADMIN)
                .orElse(false);
        if (isAdmin) {
            return;
        }
        if (!doctor.getUserId().equals(requestingUserId)) {
            throw new ForbiddenException("You are not permitted to manage this doctor's slots");
        }
    }

    private SlotResponse toResponse(AppointmentSlot slot, Doctor doctor) {
        return SlotResponse.builder()
                .id(slot.getId())
                .doctorId(slot.getDoctorId())
                .doctorName(doctor != null ? doctor.getName() : null)
                .date(slot.getDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .status(slot.getStatus())
                .build();
    }
}
