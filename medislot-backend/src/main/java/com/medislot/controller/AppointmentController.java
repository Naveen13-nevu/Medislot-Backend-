package com.medislot.controller;

import com.medislot.dto.request.AppointmentRequest;
import com.medislot.dto.request.AppointmentStatusUpdateRequest;
import com.medislot.dto.response.AppointmentResponse;
import com.medislot.dto.response.DashboardStatsResponse;
import com.medislot.security.UserPrincipal;
import com.medislot.service.AppointmentService;
import com.medislot.service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final DoctorService doctorService;

    @PostMapping("/appointments")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<AppointmentResponse> book(@AuthenticationPrincipal UserPrincipal principal,
                                                      @Valid @RequestBody AppointmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appointmentService.book(principal.getId(), request));
    }

    @GetMapping("/appointments/my")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<List<AppointmentResponse>> getMy(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(appointmentService.getMyAppointments(principal.getId()));
    }

    @GetMapping("/appointments/{id}")
    public ResponseEntity<AppointmentResponse> getById(@PathVariable String id,
                                                          @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(appointmentService.getById(id, principal.getId(), principal.getRole().name()));
    }

    @GetMapping("/doctors/{doctorId}/appointments")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public ResponseEntity<List<AppointmentResponse>> getForDoctor(@PathVariable String doctorId,
                                                                     @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(appointmentService.getForDoctor(doctorId, principal.getId(), principal.getRole().name()));
    }

    @PutMapping("/appointments/{id}/status")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public ResponseEntity<AppointmentResponse> updateStatus(@PathVariable String id,
                                                               @AuthenticationPrincipal UserPrincipal principal,
                                                               @Valid @RequestBody AppointmentStatusUpdateRequest request) {
        return ResponseEntity.ok(appointmentService.updateStatus(id, principal.getId(), principal.getRole().name(), request));
    }

    @PutMapping("/appointments/{id}/cancel")
    public ResponseEntity<AppointmentResponse> cancel(@PathVariable String id,
                                                         @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(appointmentService.cancel(id, principal.getId(), principal.getRole().name()));
    }

    @GetMapping("/patients/me/stats")
    @PreAuthorize("hasRole('PATIENT')")
    public ResponseEntity<DashboardStatsResponse> getPatientStats(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(appointmentService.getPatientStats(principal.getId()));
    }

    @GetMapping("/doctors/me/stats")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<DashboardStatsResponse> getDoctorStats(@AuthenticationPrincipal UserPrincipal principal) {
        String doctorId = doctorService.getByUserId(principal.getId()).getId();
        return ResponseEntity.ok(appointmentService.getDoctorStats(doctorId));
    }
}
