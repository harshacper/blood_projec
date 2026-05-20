package com.bloodbank.service;

import com.bloodbank.dto.AdminDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AdminService {
    AdminDTO save(AdminDTO adminDTO);
    AdminDTO update(Long id, AdminDTO adminDTO);
    void delete(Long id);
    AdminDTO findById(Long id);
    List<AdminDTO> findAll();
    Page<AdminDTO> findAll(Pageable pageable);
    Page<AdminDTO> search(String keyword, Pageable pageable);
    boolean isDuplicateUsername(String username, Long excludeId);
    boolean isDuplicateEmail(String email, Long excludeId);
}
