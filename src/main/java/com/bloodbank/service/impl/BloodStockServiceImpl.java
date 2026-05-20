package com.bloodbank.service.impl;

import com.bloodbank.entity.BloodStock;
import com.bloodbank.exception.InsufficientBloodStockException;
import com.bloodbank.exception.ResourceNotFoundException;
import com.bloodbank.repository.BloodStockRepository;
import com.bloodbank.service.BloodStockService;
import com.bloodbank.service.NotificationService;
import com.bloodbank.entity.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BloodStockServiceImpl implements BloodStockService {

    private final BloodStockRepository bloodStockRepository;
    private final NotificationService notificationService;

    @Override
    public BloodStock save(BloodStock bloodStock) {
        Optional<BloodStock> existing = bloodStockRepository.findByBloodGroup(bloodStock.getBloodGroup());
        if (existing.isPresent()) {
            BloodStock bs = existing.get();
            bs.setAvailableUnits(bs.getAvailableUnits() + bloodStock.getAvailableUnits());
            return bloodStockRepository.save(bs);
        }
        return bloodStockRepository.save(bloodStock);
    }

    @Override
    public BloodStock update(Long id, BloodStock bloodStock) {
        BloodStock existing = findById(id);
        existing.setAvailableUnits(bloodStock.getAvailableUnits());
        BloodStock saved = bloodStockRepository.save(existing);
        if (saved.isLowStock()) {
            notificationService.save(
                "⚠️ Low Blood Stock Alert",
                "Blood group " + saved.getBloodGroup() + " is running low. Only " + saved.getAvailableUnits() + " units remaining.",
                Notification.NotificationType.LOW_STOCK
            );
        }
        return saved;
    }

    @Override
    public void delete(Long id) {
        if (!bloodStockRepository.existsById(id)) {
            throw new ResourceNotFoundException("Blood stock not found with id: " + id);
        }
        bloodStockRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public BloodStock findById(Long id) {
        return bloodStockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blood stock not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BloodStock> findAll() {
        return bloodStockRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BloodStock> findByBloodGroup(String bloodGroup) {
        return bloodStockRepository.findByBloodGroup(bloodGroup);
    }

    @Override
    public void deductUnits(String bloodGroup, int units) {
        BloodStock stock = bloodStockRepository.findByBloodGroup(bloodGroup)
                .orElseThrow(() -> new ResourceNotFoundException("No blood stock for group: " + bloodGroup));

        if (stock.getAvailableUnits() < units) {
            throw new InsufficientBloodStockException(
                    "Insufficient blood stock for " + bloodGroup + ". Available: " + stock.getAvailableUnits() + ", Required: " + units);
        }

        stock.setAvailableUnits(stock.getAvailableUnits() - units);
        bloodStockRepository.save(stock);
        log.info("Deducted {} units of {} blood. Remaining: {}", units, bloodGroup, stock.getAvailableUnits());

        if (stock.isLowStock()) {
            notificationService.save(
                "⚠️ Low Stock Alert: " + bloodGroup,
                "After deduction, " + bloodGroup + " blood stock is critically low: " + stock.getAvailableUnits() + " units",
                Notification.NotificationType.LOW_STOCK
            );
        }
    }

    @Override
    public void addUnits(String bloodGroup, int units) {
        Optional<BloodStock> existing = bloodStockRepository.findByBloodGroup(bloodGroup);
        BloodStock stock;
        if (existing.isPresent()) {
            stock = existing.get();
            stock.setAvailableUnits(stock.getAvailableUnits() + units);
        } else {
            stock = BloodStock.builder().bloodGroup(bloodGroup).availableUnits(units).build();
        }
        bloodStockRepository.save(stock);
        log.info("Added {} units of {} blood. Total: {}", units, bloodGroup, stock.getAvailableUnits());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BloodStock> getLowStockItems() {
        return bloodStockRepository.findLowStockItems();
    }

    @Override
    @Transactional(readOnly = true)
    public int getTotalUnits() {
        Integer total = bloodStockRepository.getTotalBloodUnits();
        return total != null ? total : 0;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasEnoughStock(String bloodGroup, int units) {
        return bloodStockRepository.findByBloodGroup(bloodGroup)
                .map(s -> s.getAvailableUnits() >= units)
                .orElse(false);
    }
}
