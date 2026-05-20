package com.bloodbank.repository;

import com.bloodbank.entity.BloodStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BloodStockRepository extends JpaRepository<BloodStock, Long> {
    Optional<BloodStock> findByBloodGroup(String bloodGroup);

    @Query("SELECT b FROM BloodStock b WHERE b.availableUnits < 5")
    List<BloodStock> findLowStockItems();

    @Query("SELECT b FROM BloodStock b WHERE b.availableUnits = 0")
    List<BloodStock> findCriticalStockItems();

    @Query("SELECT SUM(b.availableUnits) FROM BloodStock b")
    Integer getTotalBloodUnits();
}
