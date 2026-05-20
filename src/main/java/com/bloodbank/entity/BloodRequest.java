package com.bloodbank.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "blood_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodRequest {

    public enum Status { PENDING, APPROVED, REJECTED }
    public enum PriorityLevel { LOW, MEDIUM, HIGH, CRITICAL }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Patient name is required")
    @Column(name = "patient_name", nullable = false)
    private String patientName;

    @NotBlank(message = "Blood group is required")
    @Column(name = "blood_group", nullable = false, length = 5)
    private String bloodGroup;

    @NotNull(message = "Units required is mandatory")
    @Min(value = 1, message = "Minimum 1 unit required")
    @Column(name = "units_required", nullable = false)
    private Integer unitsRequired;

    @NotBlank(message = "Hospital name is required")
    @Column(name = "hospital_name", nullable = false)
    private String hospitalName;

    @Column(name = "request_date")
    private LocalDate requestDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority_level", nullable = false)
    private PriorityLevel priorityLevel;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (status == null) status = Status.PENDING;
        if (requestDate == null) requestDate = LocalDate.now();
        if (priorityLevel == null) priorityLevel = PriorityLevel.MEDIUM;
    }

    // AI Priority Score
    public int getAIPriorityScore() {
        int score = 0;
        if (priorityLevel == PriorityLevel.CRITICAL) score += 40;
        else if (priorityLevel == PriorityLevel.HIGH) score += 30;
        else if (priorityLevel == PriorityLevel.MEDIUM) score += 20;
        else score += 10;

        // Rare blood groups get higher score
        if ("AB-".equals(bloodGroup) || "B-".equals(bloodGroup) || "A-".equals(bloodGroup) || "O-".equals(bloodGroup)) {
            score += 20;
        }
        score += Math.min(unitsRequired * 2, 20);
        return score;
    }
}
