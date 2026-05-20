package com.bloodbank.service.impl;

import com.bloodbank.dto.DashboardStatsDTO;
import com.bloodbank.entity.BloodRequest;
import com.bloodbank.entity.Notification;
import com.bloodbank.repository.*;
import com.bloodbank.service.AIService;
import com.bloodbank.service.BloodStockService;
import com.bloodbank.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final StudentRepository studentRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final BloodStockRepository bloodStockRepository;
    private final DonationRepository donationRepository;
    private final NotificationRepository notificationRepository;
    private final BloodStockService bloodStockService;
    private final AIService aiService;

    @Override
    public DashboardStatsDTO getDashboardStats() {
        // Blood stock by group
        Map<String, Integer> bloodStockByGroup = new LinkedHashMap<>();
        bloodStockRepository.findAll().forEach(s -> bloodStockByGroup.put(s.getBloodGroup(), s.getAvailableUnits()));

        // Requests by blood group
        Map<String, Long> requestsByBloodGroup = new LinkedHashMap<>();
        bloodRequestRepository.countRequestsByBloodGroup()
                .forEach(row -> requestsByBloodGroup.put((String) row[0], (Long) row[1]));

        // Students by blood group
        Map<String, Long> studentsByBloodGroup = new LinkedHashMap<>();
        studentRepository.countStudentsByBloodGroup()
                .forEach(row -> studentsByBloodGroup.put((String) row[0], (Long) row[1]));

        // Monthly donations (current year)
        Map<Integer, Long> donationsByMonth = new LinkedHashMap<>();
        for (int i = 1; i <= 12; i++) donationsByMonth.put(i, 0L);
        donationRepository.countDonationsByMonth(Year.now().getValue())
                .forEach(row -> donationsByMonth.put(((Number) row[0]).intValue(), (Long) row[1]));

        // Low stock alerts
        List<String> lowStockAlerts = bloodStockRepository.findLowStockItems().stream()
                .map(s -> s.getBloodGroup() + ": " + s.getAvailableUnits() + " units")
                .collect(Collectors.toList());

        // AI Predictions summary
        List<String> aiPredictions = aiService.predictBloodAvailability().stream()
                .filter(p -> !p.getRiskLevel().equals("LOW"))
                .map(p -> p.getBloodGroup() + " - " + p.getRiskLevel() + ": " + p.getRecommendation())
                .collect(Collectors.toList());

        // Recent notifications
        List<String> recentNotifications = notificationRepository
                .findByStatusOrderByCreatedAtDesc(Notification.NotificationStatus.UNREAD)
                .stream()
                .limit(5)
                .map(Notification::getTitle)
                .collect(Collectors.toList());

        // Donation sum by blood group
        Map<String, Integer> donationSumByBloodGroup = new LinkedHashMap<>();
        donationRepository.sumDonationsByBloodGroup()
                .forEach(row -> donationSumByBloodGroup.put((String) row[0], ((Number) row[1]).intValue()));

        return DashboardStatsDTO.builder()
                .totalStudents(studentRepository.count())
                .totalDonors(donationRepository.countDistinctDonors())
                .totalBloodRequests(bloodRequestRepository.count())
                .pendingRequests(bloodRequestRepository.countByStatus(BloodRequest.Status.PENDING))
                .approvedRequests(bloodRequestRepository.countByStatus(BloodRequest.Status.APPROVED))
                .totalNotifications(notificationRepository.count())
                .unreadNotifications(notificationRepository.countByStatus(Notification.NotificationStatus.UNREAD))
                .totalBloodUnits(bloodStockService.getTotalUnits())
                .eligibleDonors(studentRepository.countByEligibleStatus(true))
                .criticalRequests(bloodRequestRepository.countByPriorityLevel(BloodRequest.PriorityLevel.CRITICAL))
                .bloodStockByGroup(bloodStockByGroup)
                .requestsByBloodGroup(requestsByBloodGroup)
                .studentsByBloodGroup(studentsByBloodGroup)
                .donationsByMonth(donationsByMonth)
                .donationSumByBloodGroup(donationSumByBloodGroup)
                .lowStockAlerts(lowStockAlerts)
                .aiPredictions(aiPredictions)
                .recentNotifications(recentNotifications)
                .build();
    }
}
