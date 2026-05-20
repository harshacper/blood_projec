package com.bloodbank.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIPredictionDTO {

    private String bloodGroup;
    private int currentStock;
    private double avgWeeklyDemand;
    private int projectedDaysToShortage;
    private String riskLevel;           // LOW, MEDIUM, HIGH, CRITICAL
    private String recommendation;
    private List<String> eligibleDonors;
    private int donorCount;
}
