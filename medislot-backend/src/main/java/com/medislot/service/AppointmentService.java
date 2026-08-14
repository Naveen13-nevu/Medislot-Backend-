package com.medislot.service;

import com.medislot.dto.request.AppointmentRequest;
import com.medislot.dto.request.AppointmentStatusUpdateRequest;
import com.medislot.dto.response.AppointmentResponse;
import com.medislot.dto.response.DashboardStatsResponse;

import java.util.List;

public interface AppointmentService {
    AppointmentResponse book(String patientId, AppointmentRequest request);
    List<AppointmentResponse> getMyAppointments(String patientId);
    AppointmentResponse getById(String id, String requestingUserId, String requestingUserRole);
    List<AppointmentResponse> getForDoctor(String doctorId, String requestingUserId, String requestingUserRole);
    AppointmentResponse updateStatus(String id, String requestingUserId, String requestingUserRole, AppointmentStatusUpdateRequest request);
    AppointmentResponse cancel(String id, String requestingUserId, String requestingUserRole);
    DashboardStatsResponse getPatientStats(String patientId);
    DashboardStatsResponse getDoctorStats(String doctorId);
    List<AppointmentResponse> getAllForAdmin(String status, String doctorId, String patientId);
}
