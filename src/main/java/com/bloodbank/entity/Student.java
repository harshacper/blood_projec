package com.bloodbank.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid Indian phone number")
    @Column(nullable = false)
    private String phone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course course;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    @Column(name = "dob", nullable = false)
    private LocalDate dob;

    @NotBlank(message = "Blood group is required")
    @Column(name = "blood_group", nullable = false, length = 5)
    private String bloodGroup;

    @Column(name = "last_donation_date")
    private LocalDate lastDonationDate;

    @Column(name = "eligible_status")
    private Boolean eligibleStatus;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    @PreUpdate
    public void calculateEligibility() {
        if (lastDonationDate == null) {
            this.eligibleStatus = true;
        } else {
            long daysSince = ChronoUnit.DAYS.between(lastDonationDate, LocalDate.now());
            this.eligibleStatus = daysSince >= 90;
        }
    }

    public int getAge() {
        if (dob == null) return 0;
        return (int) ChronoUnit.YEARS.between(dob, LocalDate.now());
    }

    public long getDaysSinceLastDonation() {
        if (lastDonationDate == null) return -1;
        return ChronoUnit.DAYS.between(lastDonationDate, LocalDate.now());
    }

    public long getDaysUntilEligible() {
        if (lastDonationDate == null) return 0;
        long daysSince = ChronoUnit.DAYS.between(lastDonationDate, LocalDate.now());
        return Math.max(0, 90 - daysSince);
    }
}
