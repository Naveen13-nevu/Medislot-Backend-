package com.medislot.service.impl;

import com.medislot.dto.request.DoctorRequest;
import com.medislot.dto.response.DoctorResponse;
import com.medislot.entity.Doctor;
import com.medislot.entity.Role;
import com.medislot.entity.Specialization;
import com.medislot.entity.User;
import com.medislot.exception.BadRequestException;
import com.medislot.exception.ResourceNotFoundException;
import com.medislot.repository.DoctorRepository;
import com.medislot.repository.SpecializationRepository;
import com.medislot.repository.UserRepository;
import com.medislot.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final SpecializationRepository specializationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<DoctorResponse> getAll() {
        return doctorRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DoctorResponse getById(String id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));
        return toResponse(doctor);
    }

    @Override
    public DoctorResponse getByUserId(String userId) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found for this account"));
        return toResponse(doctor);
    }

    @Override
    public List<DoctorResponse> search(String keyword, String specializationId, Integer minExperience,
                                        Double maxFee, Double minFee) {
        List<Doctor> doctors = doctorRepository.findAll();

        return doctors.stream()
                .filter(d -> keyword == null || keyword.isBlank()
                        || d.getName().toLowerCase().contains(keyword.toLowerCase())
                        || (d.getSpecializationName() != null && d.getSpecializationName().toLowerCase().contains(keyword.toLowerCase())))
                .filter(d -> specializationId == null || specializationId.isBlank() || specializationId.equals(d.getSpecializationId()))
                .filter(d -> minExperience == null || (d.getExperience() != null && d.getExperience() >= minExperience))
                .filter(d -> maxFee == null || (d.getConsultationFee() != null && d.getConsultationFee() <= maxFee))
                .filter(d -> minFee == null || (d.getConsultationFee() != null && d.getConsultationFee() >= minFee))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<DoctorResponse> getBySpecialization(String specializationId) {
        return doctorRepository.findBySpecializationId(specializationId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DoctorResponse create(DoctorRequest request) {
        Specialization specialization = specializationRepository.findById(request.getSpecializationId())
                .orElseThrow(() -> new ResourceNotFoundException("Specialization not found with id: " + request.getSpecializationId()));

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new BadRequestException("Email is required to create a doctor account");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("An account with this email already exists");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BadRequestException("Password is required to create a doctor account");
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(Role.DOCTOR)
                .active(true)
                .build();
        user = userRepository.save(user);

        Doctor doctor = Doctor.builder()
                .userId(user.getId())
                .name(request.getFirstName() + " " + request.getLastName())
                .specializationId(specialization.getId())
                .specializationName(specialization.getName())
                .qualification(request.getQualification())
                .experience(request.getExperience())
                .consultationFee(request.getConsultationFee())
                .hospital(request.getHospital())
                .description(request.getDescription())
                .profileImage(request.getProfileImage())
                .build();

        doctor = doctorRepository.save(doctor);
        return toResponse(doctor);
    }

    @Override
    public DoctorResponse update(String id, DoctorRequest request) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));

        if (request.getSpecializationId() != null) {
            Specialization specialization = specializationRepository.findById(request.getSpecializationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Specialization not found with id: " + request.getSpecializationId()));
            doctor.setSpecializationId(specialization.getId());
            doctor.setSpecializationName(specialization.getName());
        }

        if (request.getQualification() != null) doctor.setQualification(request.getQualification());
        if (request.getExperience() != null) doctor.setExperience(request.getExperience());
        if (request.getConsultationFee() != null) doctor.setConsultationFee(request.getConsultationFee());
        if (request.getHospital() != null) doctor.setHospital(request.getHospital());
        if (request.getDescription() != null) doctor.setDescription(request.getDescription());
        if (request.getProfileImage() != null) doctor.setProfileImage(request.getProfileImage());

        if (request.getFirstName() != null && request.getLastName() != null) {
            doctor.setName(request.getFirstName() + " " + request.getLastName());
        }

        doctor = doctorRepository.save(doctor);
        return toResponse(doctor);
    }

    @Override
    public void delete(String id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));
        doctorRepository.delete(doctor);
        userRepository.findById(doctor.getUserId()).ifPresent(userRepository::delete);
    }

    private DoctorResponse toResponse(Doctor doctor) {
        String email = null;
        String phone = null;
        User user = userRepository.findById(doctor.getUserId()).orElse(null);
        if (user != null) {
            email = user.getEmail();
            phone = user.getPhone();
        }
        return DoctorResponse.builder()
                .id(doctor.getId())
                .userId(doctor.getUserId())
                .name(doctor.getName())
                .email(email)
                .phone(phone)
                .specializationId(doctor.getSpecializationId())
                .specializationName(doctor.getSpecializationName())
                .qualification(doctor.getQualification())
                .experience(doctor.getExperience())
                .consultationFee(doctor.getConsultationFee())
                .hospital(doctor.getHospital())
                .description(doctor.getDescription())
                .profileImage(doctor.getProfileImage())
                .build();
    }
}
