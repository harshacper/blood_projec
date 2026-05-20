package com.bloodbank.service;

import com.bloodbank.dto.DonationDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface DonationService {
    DonationDTO save(DonationDTO dto);
    void delete(Long id);
    DonationDTO findById(Long id);
    List<DonationDTO> findAll();
    Page<DonationDTO> findAll(Pageable pageable);
    List<DonationDTO> findByDonorId(Long donorId);
    List<DonationDTO> findByDateRange(LocalDate start, LocalDate end);
    long countTotal();
}
