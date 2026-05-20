package com.bloodbank.service.impl;

import com.bloodbank.dto.BloodRequestDTO;
import com.bloodbank.entity.BloodRequest;
import com.bloodbank.entity.Notification;
import com.bloodbank.exception.InsufficientBloodStockException;
import com.bloodbank.exception.ResourceNotFoundException;
import com.bloodbank.repository.BloodRequestRepository;
import com.bloodbank.service.BloodRequestService;
import com.bloodbank.service.BloodStockService;
import com.bloodbank.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BloodRequestServiceImpl implements BloodRequestService {

    private final BloodRequestRepository bloodRequestRepository;
    private final BloodStockService bloodStockService;
    private final NotificationService notificationService;

    @Override
    public BloodRequestDTO save(BloodRequestDTO dto) {
        BloodRequest request = toEntity(dto);
        // AI Priority Assignment
        if (dto.getPriorityLevel() == null) {
            request.setPriorityLevel(aiAssignPriority(dto));
        }
        request.setStatus(BloodRequest.Status.PENDING);
        request.setRequestDate(LocalDate.now());

        BloodRequest saved = bloodRequestRepository.save(request);

        if (saved.getPriorityLevel() == BloodRequest.PriorityLevel.CRITICAL) {
            notificationService.save(
                "🚨 CRITICAL Blood Request",
                "Critical " + saved.getBloodGroup() + " blood request for " + saved.getPatientName() +
                " at " + saved.getHospitalName() + " needs immediate attention!",
                Notification.NotificationType.EMERGENCY
            );
        }
        return toDTO(saved);
    }

    @Override
    public BloodRequestDTO update(Long id, BloodRequestDTO dto) {
        BloodRequest existing = bloodRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found: " + id));
        existing.setPatientName(dto.getPatientName());
        existing.setBloodGroup(dto.getBloodGroup());
        existing.setUnitsRequired(dto.getUnitsRequired());
        existing.setHospitalName(dto.getHospitalName());
        existing.setPriorityLevel(dto.getPriorityLevel());
        existing.setNotes(dto.getNotes());
        return toDTO(bloodRequestRepository.save(existing));
    }

    @Override
    public void delete(Long id) {
        if (!bloodRequestRepository.existsById(id)) {
            throw new ResourceNotFoundException("Blood request not found: " + id);
        }
        bloodRequestRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public BloodRequestDTO findById(Long id) {
        return toDTO(bloodRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found: " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BloodRequestDTO> findAll() {
        return bloodRequestRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BloodRequestDTO> findAll(Pageable pageable) {
        return bloodRequestRepository.findAll(pageable).map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BloodRequestDTO> findByStatus(BloodRequest.Status status) {
        return bloodRequestRepository.findByStatus(status).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public BloodRequestDTO approve(Long id) {
        BloodRequest request = bloodRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found: " + id));

        if (!bloodStockService.hasEnoughStock(request.getBloodGroup(), request.getUnitsRequired())) {
            throw new InsufficientBloodStockException("Insufficient stock of " + request.getBloodGroup() +
                    " to approve this request.");
        }

        bloodStockService.deductUnits(request.getBloodGroup(), request.getUnitsRequired());
        request.setStatus(BloodRequest.Status.APPROVED);
        BloodRequest saved = bloodRequestRepository.save(request);

        notificationService.save(
            "✅ Blood Request Approved",
            "Request for " + request.getUnitsRequired() + " units of " + request.getBloodGroup() +
            " for patient " + request.getPatientName() + " has been approved.",
            Notification.NotificationType.GENERAL
        );

        log.info("Approved blood request {} - {} units of {}", id, request.getUnitsRequired(), request.getBloodGroup());
        return toDTO(saved);
    }

    @Override
    public BloodRequestDTO reject(Long id) {
        BloodRequest request = bloodRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found: " + id));
        request.setStatus(BloodRequest.Status.REJECTED);
        return toDTO(bloodRequestRepository.save(request));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BloodRequestDTO> getPendingPrioritized() {
        return bloodRequestRepository.findAll().stream()
                .filter(r -> r.getStatus() == BloodRequest.Status.PENDING)
                .sorted(Comparator.comparingInt(BloodRequest::getAIPriorityScore).reversed())
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(BloodRequest.Status status) {
        return bloodRequestRepository.countByStatus(status);
    }

    // AI Priority Assignment Logic
    private BloodRequest.PriorityLevel aiAssignPriority(BloodRequestDTO dto) {
        int score = 0;
        // Rare blood groups
        if (dto.getBloodGroup() != null &&
            (dto.getBloodGroup().contains("-") || "AB".equals(dto.getBloodGroup().replace("+", "").replace("-", "")))) {
            score += 20;
        }
        // Large quantity
        if (dto.getUnitsRequired() != null && dto.getUnitsRequired() >= 5) score += 20;
        if (dto.getUnitsRequired() != null && dto.getUnitsRequired() >= 3) score += 10;

        if (score >= 40) return BloodRequest.PriorityLevel.CRITICAL;
        if (score >= 25) return BloodRequest.PriorityLevel.HIGH;
        if (score >= 10) return BloodRequest.PriorityLevel.MEDIUM;
        return BloodRequest.PriorityLevel.LOW;
    }

    private BloodRequestDTO toDTO(BloodRequest entity) {
        return BloodRequestDTO.builder()
                .id(entity.getId())
                .patientName(entity.getPatientName())
                .bloodGroup(entity.getBloodGroup())
                .unitsRequired(entity.getUnitsRequired())
                .hospitalName(entity.getHospitalName())
                .requestDate(entity.getRequestDate())
                .status(entity.getStatus())
                .priorityLevel(entity.getPriorityLevel())
                .notes(entity.getNotes())
                .createdAt(entity.getCreatedAt())
                .aiPriorityScore(entity.getAIPriorityScore())
                .build();
    }

    private BloodRequest toEntity(BloodRequestDTO dto) {
        BloodRequest entity = new BloodRequest();
        entity.setPatientName(dto.getPatientName());
        entity.setBloodGroup(dto.getBloodGroup());
        entity.setUnitsRequired(dto.getUnitsRequired());
        entity.setHospitalName(dto.getHospitalName());
        entity.setPriorityLevel(dto.getPriorityLevel());
        entity.setNotes(dto.getNotes());
        return entity;
    }
}
