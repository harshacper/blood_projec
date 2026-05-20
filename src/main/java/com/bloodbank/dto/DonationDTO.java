package com.bloodbank.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DonationDTO {

    private Long id;

    @NotNull(message = "Donor ID is required")
    private Long donorId;

    private String donorName;
    private String donorEmail;

    @NotNull(message = "Donation date is required")
    private LocalDate donationDate;

    private String bloodGroup;

    @NotNull(message = "Units donated is required")
    @Min(value = 1)
    @Max(value = 3)
    private Integer unitsDonated;

    private String notes;
    private LocalDateTime createdAt;
}
