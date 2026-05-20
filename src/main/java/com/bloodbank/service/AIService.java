package com.bloodbank.service;

import com.bloodbank.dto.AIPredictionDTO;
import com.bloodbank.dto.StudentDTO;

import java.util.List;

public interface AIService {
    List<AIPredictionDTO> predictBloodAvailability();
    AIPredictionDTO predictForBloodGroup(String bloodGroup);
    List<StudentDTO> recommendDonors(String bloodGroup, int requiredUnits);
    List<StudentDTO> detectDuplicateDonors();
    String getEmergencyPriorityAnalysis();
}
