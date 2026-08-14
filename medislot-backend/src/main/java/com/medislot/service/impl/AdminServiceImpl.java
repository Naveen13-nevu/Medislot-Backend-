package com.medislot.service.impl;

import com.medislot.dto.response.DashboardStatsResponse;
import com.medislot.entity.AppointmentStatus;
import com.medislot.entity.Role;
import com.medislot.repository.AppointmentRepository;
import com.medislot.repository.DoctorRepository;
import com.medislot.repository.UserRepository;
import com.medislot.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    @Override
    public DashboardStatsResponse getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalPatients = userRepository.findByRole(Role.PATIENT).size();
        long totalDoctors = doctorRepository.count();
        long totalAppointments = appointmentRepository.count();

        LocalDate today = LocalDate.now();
        long todaysAppointments = appointmentRepository.findAll().stream()
                .filter(a -> a.getAppointmentDate() != null && a.getAppointmentDate().isEqual(today)
                        && a.getStatus() != AppointmentStatus.CANCELLED)
                .count();

        return DashboardStatsResponse.builder()
                .totalUsers(totalUsers)
                .totalPatients(totalPatients)
                .totalDoctors(totalDoctors)
                .totalAppointments(totalAppointments)
                .todaysAppointments(todaysAppointments)
                .build();
    }
}
