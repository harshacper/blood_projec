package com.bloodbank.repository;

import com.bloodbank.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Page<Student> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String name, String email, Pageable pageable);

    List<Student> findByCourse_Id(Long courseId);

    List<Student> findByBloodGroup(String bloodGroup);

    List<Student> findByEligibleStatus(Boolean eligible);

    Optional<Student> findByEmail(String email);

    Optional<Student> findByPhone(String phone);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    @Query("SELECT s FROM Student s WHERE s.bloodGroup = :bloodGroup AND s.eligibleStatus = true")
    List<Student> findEligibleDonorsByBloodGroup(@Param("bloodGroup") String bloodGroup);

    @Query("SELECT s FROM Student s WHERE s.lastDonationDate <= :date AND s.eligibleStatus = false")
    List<Student> findDonorsEligibleAfterDate(@Param("date") LocalDate date);

    @Query("SELECT s.bloodGroup, COUNT(s) FROM Student s GROUP BY s.bloodGroup")
    List<Object[]> countStudentsByBloodGroup();

    @Query("SELECT s FROM Student s WHERE s.name LIKE %:keyword% OR s.email LIKE %:keyword% OR s.phone LIKE %:keyword%")
    Page<Student> searchStudents(@Param("keyword") String keyword, Pageable pageable);

    long countByEligibleStatus(Boolean eligible);
}
