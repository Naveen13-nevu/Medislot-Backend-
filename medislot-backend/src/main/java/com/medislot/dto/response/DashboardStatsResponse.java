package com.medislot.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {
    // Admin-oriented fields
    private long totalUsers;
    private long totalPatients;
    private long totalDoctors;
    private long totalAppointments;
    private long todaysAppointments;

    // Patient/Doctor-oriented fields
    private long totalCount;
    private long upcomingCount;
    private long completedCount;
    private long cancelledCount;
    private long pendingCount;
}
