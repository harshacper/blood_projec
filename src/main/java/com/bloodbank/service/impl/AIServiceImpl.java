package com.bloodbank.service.impl;

import com.bloodbank.dto.AIPredictionDTO;
import com.bloodbank.dto.StudentDTO;
import com.bloodbank.entity.BloodRequest;
import com.bloodbank.entity.BloodStock;
import com.bloodbank.entity.Student;
import com.bloodbank.repository.BloodRequestRepository;
import com.bloodbank.repository.BloodStockRepository;
import com.bloodbank.repository.DonationRepository;
import com.bloodbank.repository.StudentRepository;
import com.bloodbank.service.AIService;
import com.bloodbank.service.impl.StudentServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class AIServiceImpl implements AIService {

    private static final List<String> ALL_BLOOD_GROUPS =
            List.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");

    private final BloodStockRepository bloodStockRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final StudentRepository studentRepository;
    private final DonationRepository donationRepository;
    private final StudentServiceImpl studentServiceImpl;

    @Override
    public List<AIPredictionDTO> predictBloodAvailability() {
        return ALL_BLOOD_GROUPS.stream()
                .map(this::predictForBloodGroup)
                .collect(Collectors.toList());
    }

    @Override
    public AIPredictionDTO predictForBloodGroup(String bloodGroup) {
        // Current stock
        int currentStock = bloodStockRepository.findByBloodGroup(bloodGroup)
                .map(BloodStock::getAvailableUnits)
                .orElse(0);

        // Calculate average weekly demand from last 30 days
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        List<BloodRequest> recentRequests = bloodRequestRepository
                .findRequestsBetweenDates(thirtyDaysAgo, LocalDate.now())
                .stream()
                .filter(r -> r.getBloodGroup().equals(bloodGroup) && r.getStatus() == BloodRequest.Status.APPROVED)
                .collect(Collectors.toList());

        int totalUnitsUsed = recentRequests.stream().mapToInt(BloodRequest::getUnitsRequired).sum();
        double avgWeeklyDemand = (totalUnitsUsed / 30.0) * 7;

        // Days to shortage
        int projectedDays = avgWeeklyDemand > 0
                ? (int) (currentStock / (avgWeeklyDemand / 7))
                : Integer.MAX_VALUE;

        // Risk level
        String riskLevel;
        String recommendation;
        if (projectedDays == Integer.MAX_VALUE || projectedDays > 30) {
            riskLevel = "LOW";
            recommendation = "Stock is adequate. Monitor weekly.";
        } else if (projectedDays > 14) {
            riskLevel = "MEDIUM";
            recommendation = "Organize a blood donation camp within 2 weeks.";
        } else if (projectedDays > 7) {
            riskLevel = "HIGH";
            recommendation = "Urgent: Contact eligible donors immediately. Stock will run out soon.";
        } else {
            riskLevel = "CRITICAL";
            recommendation = "EMERGENCY: Immediate blood donation drive required! Contact blood bank networks.";
        }

        // Eligible donors for this blood group
        List<Student> eligibleDonors = studentRepository.findEligibleDonorsByBloodGroup(bloodGroup);

        return AIPredictionDTO.builder()
                .bloodGroup(bloodGroup)
                .currentStock(currentStock)
                .avgWeeklyDemand(Math.round(avgWeeklyDemand * 100.0) / 100.0)
                .projectedDaysToShortage(Math.min(projectedDays, 999))
                .riskLevel(riskLevel)
                .recommendation(recommendation)
                .donorCount(eligibleDonors.size())
                .eligibleDonors(eligibleDonors.stream()
                        .limit(5)
                        .map(s -> s.getName() + " (" + s.getPhone() + ")")
                        .collect(Collectors.toList()))
                .build();
    }

    @Override
    public List<StudentDTO> recommendDonors(String bloodGroup, int requiredUnits) {
        // Blood compatibility matching
        List<String> compatibleGroups = getCompatibleDonorGroups(bloodGroup);

        return studentRepository.findAll().stream()
                .filter(s -> s.getEligibleStatus() != null && s.getEligibleStatus())
                .filter(s -> compatibleGroups.contains(s.getBloodGroup()))
                .sorted(Comparator.comparingLong(Student::getDaysSinceLastDonation).reversed())
                .map(studentServiceImpl::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<StudentDTO> detectDuplicateDonors() {
        List<Student> allStudents = studentRepository.findAll();
        Set<Long> duplicateIds = new HashSet<>();

        for (int i = 0; i < allStudents.size(); i++) {
            for (int j = i + 1; j < allStudents.size(); j++) {
                Student a = allStudents.get(i);
                Student b = allStudents.get(j);

                // Exact phone/email match
                if (a.getPhone().equals(b.getPhone()) || a.getEmail().equalsIgnoreCase(b.getEmail())) {
                    duplicateIds.add(a.getId());
                    duplicateIds.add(b.getId());
                }
                // Similar name + same blood group (likely same person)
                if (isSimilarName(a.getName(), b.getName()) && a.getBloodGroup().equals(b.getBloodGroup())) {
                    duplicateIds.add(a.getId());
                    duplicateIds.add(b.getId());
                }
            }
        }

        return allStudents.stream()
                .filter(s -> duplicateIds.contains(s.getId()))
                .map(studentServiceImpl::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public String getEmergencyPriorityAnalysis() {
        long criticalCount = bloodRequestRepository.countByPriorityLevel(BloodRequest.PriorityLevel.CRITICAL);
        long highCount = bloodRequestRepository.countByPriorityLevel(BloodRequest.PriorityLevel.HIGH);
        List<BloodStock> lowStock = bloodStockRepository.findLowStockItems();

        StringBuilder analysis = new StringBuilder();
        analysis.append("🤖 AI Emergency Analysis Report\n");
        analysis.append("=".repeat(40)).append("\n");
        analysis.append("Critical Requests: ").append(criticalCount).append("\n");
        analysis.append("High Priority Requests: ").append(highCount).append("\n");
        analysis.append("Low Stock Blood Groups: ").append(lowStock.size()).append("\n");

        if (criticalCount > 0 || !lowStock.isEmpty()) {
            analysis.append("\n⚠️ IMMEDIATE ACTION REQUIRED\n");
            lowStock.forEach(s -> analysis.append("  - ").append(s.getBloodGroup())
                    .append(": ").append(s.getAvailableUnits()).append(" units\n"));
        } else {
            analysis.append("\n✅ Blood bank situation is STABLE\n");
        }
        return analysis.toString();
    }

    private boolean isSimilarName(String name1, String name2) {
        if (name1 == null || name2 == null) return false;
        String n1 = name1.toLowerCase().replaceAll("\\s+", "");
        String n2 = name2.toLowerCase().replaceAll("\\s+", "");
        if (n1.equals(n2)) return true;
        // Simple similarity: if one contains the other
        return n1.length() > 3 && n2.length() > 3 &&
               (n1.contains(n2.substring(0, Math.min(4, n2.length()))) ||
                n2.contains(n1.substring(0, Math.min(4, n1.length()))));
    }

    private List<String> getCompatibleDonorGroups(String recipientGroup) {
        return switch (recipientGroup) {
            case "A+" -> List.of("A+", "A-", "O+", "O-");
            case "A-" -> List.of("A-", "O-");
            case "B+" -> List.of("B+", "B-", "O+", "O-");
            case "B-" -> List.of("B-", "O-");
            case "AB+" -> List.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
            case "AB-" -> List.of("A-", "B-", "AB-", "O-");
            case "O+" -> List.of("O+", "O-");
            case "O-" -> List.of("O-");
            default -> List.of(recipientGroup);
        };
    }
}
