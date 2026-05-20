package com.bloodbank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "blood_stock")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "blood_group", nullable = false, unique = true, length = 5)
    private String bloodGroup;

    @Column(name = "available_units", nullable = false)
    private Integer availableUnits;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public boolean isLowStock() {
        return availableUnits != null && availableUnits < 5;
    }

    public boolean isCriticalStock() {
        return availableUnits != null && availableUnits == 0;
    }

    public String getStockStatus() {
        if (availableUnits == null || availableUnits == 0) return "CRITICAL";
        if (availableUnits < 5) return "LOW";
        if (availableUnits < 15) return "MODERATE";
        return "ADEQUATE";
    }
}
