package com.bloodbank.dto;

import com.bloodbank.entity.BloodRequest;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodRequestDTO {

    private Long id;

    @NotBlank(message = "Patient name is required")
    private String patientName;

    @NotBlank(message = "Blood group is required")
    private String bloodGroup;

    @NotNull(message = "Units required is mandatory")
    @Min(value = 1)
    private Integer unitsRequired;

    @NotBlank(message = "Hospital name is required")
    private String hospitalName;

    private LocalDate requestDate;
    private BloodRequest.Status status;
    private BloodRequest.PriorityLevel priorityLevel;
    private String notes;
    private LocalDateTime createdAt;
    private int aiPriorityScore;
}
