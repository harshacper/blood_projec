package com.bloodbank.service;

import com.bloodbank.dto.StudentDTO;
import com.bloodbank.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StudentService {
    StudentDTO save(StudentDTO studentDTO);
    StudentDTO update(Long id, StudentDTO studentDTO);
    void delete(Long id);
    StudentDTO findById(Long id);
    List<StudentDTO> findAll();
    Page<StudentDTO> findAll(Pageable pageable);
    Page<StudentDTO> search(String keyword, Pageable pageable);
    List<StudentDTO> findByBloodGroup(String bloodGroup);
    List<StudentDTO> findEligibleDonors(String bloodGroup);
    boolean isDuplicateEmail(String email, Long excludeId);
    boolean isDuplicatePhone(String phone, Long excludeId);
    void updateEligibilityStatuses();
    long countEligible();
    long countTotal();
}
