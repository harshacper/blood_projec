package com.bloodbank.service.impl;

import com.bloodbank.dto.StudentDTO;
import com.bloodbank.entity.Course;
import com.bloodbank.entity.Student;
import com.bloodbank.exception.DuplicateDonorException;
import com.bloodbank.exception.ResourceNotFoundException;
import com.bloodbank.repository.CourseRepository;
import com.bloodbank.repository.StudentRepository;
import com.bloodbank.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @Override
    public StudentDTO save(StudentDTO dto) {
        // Duplicate detection
        if (studentRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateDonorException("A student with email " + dto.getEmail() + " already exists");
        }
        if (studentRepository.existsByPhone(dto.getPhone())) {
            throw new DuplicateDonorException("A student with phone " + dto.getPhone() + " already exists");
        }

        Student student = toEntity(dto);
        student.calculateEligibility();
        return toDTO(studentRepository.save(student));
    }

    @Override
    public StudentDTO update(Long id, StudentDTO dto) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        // Check duplicates excluding current
        if (isDuplicateEmail(dto.getEmail(), id)) {
            throw new DuplicateDonorException("Email already taken by another student");
        }
        if (isDuplicatePhone(dto.getPhone(), id)) {
            throw new DuplicateDonorException("Phone already taken by another student");
        }

        existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setPhone(dto.getPhone());
        existing.setDob(dto.getDob());
        existing.setBloodGroup(dto.getBloodGroup());
        existing.setLastDonationDate(dto.getLastDonationDate());

        if (dto.getCourseId() != null) {
            Course course = courseRepository.findById(dto.getCourseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
            existing.setCourse(course);
        }

        existing.calculateEligibility();
        return toDTO(studentRepository.save(existing));
    }

    @Override
    public void delete(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDTO findById(Long id) {
        return toDTO(studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDTO> findAll() {
        return studentRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentDTO> findAll(Pageable pageable) {
        return studentRepository.findAll(pageable).map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentDTO> search(String keyword, Pageable pageable) {
        return studentRepository.searchStudents(keyword, pageable).map(this::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDTO> findByBloodGroup(String bloodGroup) {
        return studentRepository.findByBloodGroup(bloodGroup).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentDTO> findEligibleDonors(String bloodGroup) {
        // Include compatible blood groups
        List<String> compatibleGroups = getCompatibleBloodGroups(bloodGroup);
        return studentRepository.findAll().stream()
                .filter(s -> s.getEligibleStatus() != null && s.getEligibleStatus())
                .filter(s -> compatibleGroups.contains(s.getBloodGroup()))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDuplicateEmail(String email, Long excludeId) {
        return studentRepository.findByEmail(email)
                .filter(s -> !s.getId().equals(excludeId))
                .isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isDuplicatePhone(String phone, Long excludeId) {
        return studentRepository.findByPhone(phone)
                .filter(s -> !s.getId().equals(excludeId))
                .isPresent();
    }

    @Override
    @Scheduled(cron = "0 0 6 * * *") // Every day at 6 AM
    public void updateEligibilityStatuses() {
        log.info("Running scheduled eligibility update...");
        List<Student> students = studentRepository.findAll();
        students.forEach(s -> {
            s.calculateEligibility();
            studentRepository.save(s);
        });
        log.info("Eligibility updated for {} students", students.size());
    }

    @Override
    @Transactional(readOnly = true)
    public long countEligible() {
        return studentRepository.countByEligibleStatus(true);
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotal() {
        return studentRepository.count();
    }

    private List<String> getCompatibleBloodGroups(String bloodGroup) {
        return switch (bloodGroup) {
            case "A+" -> List.of("A+", "A-", "O+", "O-");
            case "A-" -> List.of("A-", "O-");
            case "B+" -> List.of("B+", "B-", "O+", "O-");
            case "B-" -> List.of("B-", "O-");
            case "AB+" -> List.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
            case "AB-" -> List.of("A-", "B-", "AB-", "O-");
            case "O+" -> List.of("O+", "O-");
            case "O-" -> List.of("O-");
            default -> List.of(bloodGroup);
        };
    }

    public StudentDTO toDTO(Student student) {
        if (student == null) return null;
        return StudentDTO.builder()
                .id(student.getId())
                .name(student.getName())
                .email(student.getEmail())
                .phone(student.getPhone())
                .courseId(student.getCourse() != null ? student.getCourse().getId() : null)
                .courseName(student.getCourse() != null ? student.getCourse().getName() : "N/A")
                .dob(student.getDob())
                .bloodGroup(student.getBloodGroup())
                .lastDonationDate(student.getLastDonationDate())
                .eligibleStatus(student.getEligibleStatus())
                .createdAt(student.getCreatedAt())
                .age(student.getAge())
                .daysSinceLastDonation(student.getDaysSinceLastDonation())
                .daysUntilEligible(student.getDaysUntilEligible())
                .build();
    }

    private Student toEntity(StudentDTO dto) {
        Student student = new Student();
        student.setName(dto.getName());
        student.setEmail(dto.getEmail());
        student.setPhone(dto.getPhone());
        student.setDob(dto.getDob());
        student.setBloodGroup(dto.getBloodGroup());
        student.setLastDonationDate(dto.getLastDonationDate());

        if (dto.getCourseId() != null) {
            courseRepository.findById(dto.getCourseId()).ifPresent(student::setCourse);
        }
        return student;
    }
}
