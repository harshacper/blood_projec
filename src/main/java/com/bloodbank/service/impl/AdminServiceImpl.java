package com.bloodbank.service.impl;

import com.bloodbank.dto.AdminDTO;
import com.bloodbank.entity.Admin;
import com.bloodbank.exception.DuplicateDonorException;
import com.bloodbank.exception.ResourceNotFoundException;
import com.bloodbank.repository.AdminRepository;
import com.bloodbank.service.AdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AdminDTO save(AdminDTO dto) {
        // Duplicate detection
        if (adminRepository.existsByUsername(dto.getUsername())) {
            throw new DuplicateDonorException("Username '" + dto.getUsername() + "' already exists");
        }
        
        Admin existing = adminRepository.findByUsername("dummy_check")
                .filter(a -> a.getEmail() != null && a.getEmail().equals(dto.getEmail()))
                .orElse(null);
        
        if (existing != null) {
            throw new DuplicateDonorException("Email '" + dto.getEmail() + "' already exists");
        }

        Admin admin = Admin.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .email(dto.getEmail())
                .role(dto.getRole() != null ? dto.getRole() : "ROLE_ADMIN")
                .enabled(dto.getEnabled() != null ? dto.getEnabled() : true)
                .build();

        Admin saved = adminRepository.save(admin);
        log.info("Admin user created: {}", saved.getUsername());
        return toDTO(saved);
    }

    @Override
    public AdminDTO update(Long id, AdminDTO dto) {
        Admin existing = adminRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found with id: " + id));

        // Check username uniqueness excluding current
        if (isDuplicateUsername(dto.getUsername(), id)) {
            throw new DuplicateDonorException("Username already taken by another admin");
        }

        // Check email uniqueness excluding current
        if (isDuplicateEmail(dto.getEmail(), id)) {
            throw new DuplicateDonorException("Email already taken by another admin");
        }

        existing.setUsername(dto.getUsername());
        existing.setEmail(dto.getEmail());
        existing.setRole(dto.getRole() != null ? dto.getRole() : "ROLE_ADMIN");
        existing.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);

        // Only update password if a new one is provided
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            existing.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        Admin updated = adminRepository.save(existing);
        log.info("Admin user updated: {}", updated.getUsername());
        return toDTO(updated);
    }

    @Override
    public void delete(Long id) {
        if (!adminRepository.existsById(id)) {
            throw new ResourceNotFoundException("Admin user not found with id: " + id);
        }
        adminRepository.deleteById(id);
        log.info("Admin user deleted with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDTO findById(Long id) {
        return toDTO(adminRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found with id: " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminDTO> findAll() {
        return adminRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminDTO> findAll(Pageable pageable) {
        return adminRepository.findAll(pageable).map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminDTO> search(String keyword, Pageable pageable) {
        // Since we don't have a custom query, we'll get all and filter
        // In production, you'd want to add custom @Query methods to AdminRepository
        List<AdminDTO> allAdmins = adminRepository.findAll().stream()
                .filter(admin -> admin.getUsername().toLowerCase().contains(keyword.toLowerCase()) || 
                               admin.getEmail().toLowerCase().contains(keyword.toLowerCase()))
                .map(this::toDTO)
                .collect(Collectors.toList());
        
        // Create a simple Page implementation from the filtered list
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), allAdmins.size());
        List<AdminDTO> pageContent = allAdmins.subList(start, end);
        
        return new org.springframework.data.domain.PageImpl<>(pageContent, pageable, allAdmins.size());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDuplicateUsername(String username, Long excludeId) {
        return adminRepository.findByUsername(username)
                .filter(admin -> !admin.getId().equals(excludeId))
                .isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDuplicateEmail(String email, Long excludeId) {
        return adminRepository.findAll().stream()
                .filter(admin -> admin.getEmail() != null && admin.getEmail().equals(email))
                .filter(admin -> !admin.getId().equals(excludeId))
                .findFirst()
                .isPresent();
    }

    private AdminDTO toDTO(Admin admin) {
        return AdminDTO.builder()
                .id(admin.getId())
                .username(admin.getUsername())
                .email(admin.getEmail())
                .role(admin.getRole())
                .enabled(admin.getEnabled())
                .build();
    }
}
