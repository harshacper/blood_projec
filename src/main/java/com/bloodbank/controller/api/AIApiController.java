package com.bloodbank.controller.api;

import com.bloodbank.dto.AIPredictionDTO;
import com.bloodbank.dto.StudentDTO;
import com.bloodbank.service.AIService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Tag(name = "AI Features API", description = "AI-powered analytics and prediction endpoints")
public class AIApiController {

    private final AIService aiService;

    @GetMapping("/predictions")
    @Operation(summary = "Get AI blood availability predictions for all blood groups")
    public ResponseEntity<List<AIPredictionDTO>> getPredictions() {
        return ResponseEntity.ok(aiService.predictBloodAvailability());
    }

    @GetMapping("/predictions/{bloodGroup}")
    @Operation(summary = "Get AI prediction for specific blood group")
    public ResponseEntity<AIPredictionDTO> getPredictionForGroup(@PathVariable String bloodGroup) {
        return ResponseEntity.ok(aiService.predictForBloodGroup(bloodGroup));
    }

    @GetMapping("/recommend-donors")
    @Operation(summary = "AI donor recommendation by blood group compatibility")
    public ResponseEntity<List<StudentDTO>> recommendDonors(
            @RequestParam String bloodGroup,
            @RequestParam(defaultValue = "1") int units) {
        return ResponseEntity.ok(aiService.recommendDonors(bloodGroup, units));
    }

    @GetMapping("/duplicate-donors")
    @Operation(summary = "AI duplicate donor detection")
    public ResponseEntity<List<StudentDTO>> detectDuplicates() {
        return ResponseEntity.ok(aiService.detectDuplicateDonors());
    }

    @GetMapping("/emergency-analysis")
    @Operation(summary = "AI emergency request priority analysis")
    public ResponseEntity<String> getEmergencyAnalysis() {
        return ResponseEntity.ok(aiService.getEmergencyPriorityAnalysis());
    }
}
