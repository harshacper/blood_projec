package com.bloodbank.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDTO {

    // Summary Cards
    private long totalStudents;
    private long totalDonors;
    private long totalBloodRequests;
    private long pendingRequests;
    private long approvedRequests;
    private long totalNotifications;
    private long unreadNotifications;
    private int totalBloodUnits;
    private long eligibleDonors;
    private long criticalRequests;

    // Chart Data
    private Map<String, Integer> bloodStockByGroup;       // Blood group -> units
    private Map<String, Long> requestsByBloodGroup;       // Blood group -> count
    private Map<String, Long> studentsByBloodGroup;       // Blood group -> count
    private Map<Integer, Long> donationsByMonth;          // Month -> count
    private Map<String, Integer> donationSumByBloodGroup; // Blood group -> total units

    // AI Insights
    private List<String> lowStockAlerts;
    private List<String> aiPredictions;
    private long duplicateDonorCount;
    private List<String> recentNotifications;
}
