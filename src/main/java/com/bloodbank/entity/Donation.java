package com.bloodbank.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "donations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Donation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donor_id", nullable = false)
    @ToString.Exclude
    private Student donor;

    @NotNull(message = "Donation date is required")
    @Column(name = "donation_date", nullable = false)
    private LocalDate donationDate;

    @Column(name = "blood_group", length = 5)
    private String bloodGroup;

    @NotNull(message = "Units donated is required")
    @Min(value = 1, message = "Minimum 1 unit")
    @Max(value = 3, message = "Maximum 3 units per donation")
    @Column(name = "units_donated", nullable = false)
    private Integer unitsDonated;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (donationDate == null) donationDate = LocalDate.now();
        if (donor != null && bloodGroup == null) {
            bloodGroup = donor.getBloodGroup();
        }
    }
}
