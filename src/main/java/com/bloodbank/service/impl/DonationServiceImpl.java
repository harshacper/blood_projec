package com.bloodbank.service.impl;

import com.bloodbank.dto.DonationDTO;
import com.bloodbank.entity.Donation;
import com.bloodbank.entity.Student;
import com.bloodbank.exception.ResourceNotFoundException;
import com.bloodbank.repository.DonationRepository;
import com.bloodbank.repository.StudentRepository;
import com.bloodbank.service.BloodStockService;
import com.bloodbank.service.DonationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DonationServiceImpl implements DonationService {

    private final DonationRepository donationRepository;
    private final StudentRepository studentRepository;
    private final BloodStockService bloodStockService;

    @Override
    public DonationDTO save(DonationDTO dto) {
        Student donor = studentRepository.findById(dto.getDonorId())
                .orElseThrow(() -> new ResourceNotFoundException("Donor not found: " + dto.getDonorId()));

        if (Boolean.FALSE.equals(donor.getEligibleStatus())) {
            throw new IllegalStateException("Donor is not eligible to donate. Must wait 90 days from last donation.");
        }

        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setDonationDate(dto.getDonationDate() != null ? dto.getDonationDate() : LocalDate.now());
        donation.setBloodGroup(donor.getBloodGroup());
        donation.setUnitsDonated(dto.getUnitsDonated());
        donation.setNotes(dto.getNotes());

        Donation saved = donationRepository.save(donation);

        // Update donor's last donation date
        donor.setLastDonationDate(saved.getDonationDate());
        donor.calculateEligibility();
        studentRepository.save(donor);

        // Add units to blood stock
        bloodStockService.addUnits(donor.getBloodGroup(), saved.getUnitsDonated());

        log.info("Donation recorded for donor {} - {} units of {}", donor.getName(), dto.getUnitsDonated(), donor.getBloodGroup());
        return toDTO(saved);
    }

    @Override
    public void delete(Long id) {
        if (!donationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Donation not found: " + id);
        }
        donationRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public DonationDTO findById(Long id) {
        return toDTO(donationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donation not found: " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonationDTO> findAll() {
        return donationRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DonationDTO> findAll(Pageable pageable) {
        return donationRepository.findAll(pageable).map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonationDTO> findByDonorId(Long donorId) {
        return donationRepository.findByDonor_Id(donorId).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonationDTO> findByDateRange(LocalDate start, LocalDate end) {
        return donationRepository.findByDonationDateBetween(start, end).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotal() {
        return donationRepository.count();
    }

    private DonationDTO toDTO(Donation donation) {
        return DonationDTO.builder()
                .id(donation.getId())
                .donorId(donation.getDonor() != null ? donation.getDonor().getId() : null)
                .donorName(donation.getDonor() != null ? donation.getDonor().getName() : "Unknown")
                .donorEmail(donation.getDonor() != null ? donation.getDonor().getEmail() : "")
                .donationDate(donation.getDonationDate())
                .bloodGroup(donation.getBloodGroup())
                .unitsDonated(donation.getUnitsDonated())
                .notes(donation.getNotes())
                .createdAt(donation.getCreatedAt())
                .build();
    }
}
