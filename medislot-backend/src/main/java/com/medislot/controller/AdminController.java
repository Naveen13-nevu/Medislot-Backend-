package com.medislot.controller;

import com.medislot.dto.response.AppointmentResponse;
import com.medislot.dto.response.DashboardStatsResponse;
import com.medislot.dto.response.DoctorResponse;
import com.medislot.dto.response.UserResponse;
import com.medislot.service.AdminService;
import com.medislot.service.AppointmentService;
import com.medislot.service.DoctorService;
import com.medislot.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStatsResponse> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<DoctorResponse>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.getAll());
    }

    @GetMapping("/patients")
    public ResponseEntity<List<UserResponse>> getAllPatients() {
        return ResponseEntity.ok(userService.getAllPatients());
    }

    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentResponse>> getAllAppointments(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String doctorId,
            @RequestParam(required = false) String patientId) {
        return ResponseEntity.ok(appointmentService.getAllForAdmin(status, doctorId, patientId));
    }
}
