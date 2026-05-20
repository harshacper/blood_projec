package com.bloodbank.service;

import com.bloodbank.dto.BloodRequestDTO;
import com.bloodbank.entity.BloodRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BloodRequestService {
    BloodRequestDTO save(BloodRequestDTO dto);
    BloodRequestDTO update(Long id, BloodRequestDTO dto);
    void delete(Long id);
    BloodRequestDTO findById(Long id);
    List<BloodRequestDTO> findAll();
    Page<BloodRequestDTO> findAll(Pageable pageable);
    List<BloodRequestDTO> findByStatus(BloodRequest.Status status);
    BloodRequestDTO approve(Long id);
    BloodRequestDTO reject(Long id);
    List<BloodRequestDTO> getPendingPrioritized();
    long countByStatus(BloodRequest.Status status);
}
