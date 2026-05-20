package com.bloodbank.service;

import com.bloodbank.entity.BloodStock;

import java.util.List;
import java.util.Optional;

public interface BloodStockService {
    BloodStock save(BloodStock bloodStock);
    BloodStock update(Long id, BloodStock bloodStock);
    void delete(Long id);
    BloodStock findById(Long id);
    List<BloodStock> findAll();
    Optional<BloodStock> findByBloodGroup(String bloodGroup);
    void deductUnits(String bloodGroup, int units);
    void addUnits(String bloodGroup, int units);
    List<BloodStock> getLowStockItems();
    int getTotalUnits();
    boolean hasEnoughStock(String bloodGroup, int units);
}
