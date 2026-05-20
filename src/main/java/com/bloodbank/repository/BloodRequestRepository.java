package com.bloodbank.repository;

import com.bloodbank.entity.BloodRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BloodRequestRepository extends JpaRepository<BloodRequest, Long> {

    List<BloodRequest> findByStatus(BloodRequest.Status status);

    Page<BloodRequest> findByStatus(BloodRequest.Status status, Pageable pageable);

    List<BloodRequest> findByPriorityLevel(BloodRequest.PriorityLevel priority);

    List<BloodRequest> findByBloodGroup(String bloodGroup);

    Page<BloodRequest> findByPatientNameContainingIgnoreCase(String name, Pageable pageable);

    long countByStatus(BloodRequest.Status status);

    @Query("SELECT r.bloodGroup, COUNT(r) FROM BloodRequest r GROUP BY r.bloodGroup ORDER BY COUNT(r) DESC")
    List<Object[]> countRequestsByBloodGroup();

    @Query("SELECT r FROM BloodRequest r WHERE r.requestDate BETWEEN :startDate AND :endDate")
    List<BloodRequest> findRequestsBetweenDates(@Param("startDate") LocalDate start,
                                                 @Param("endDate") LocalDate end);

    @Query("SELECT r FROM BloodRequest r WHERE r.status = 'PENDING' ORDER BY r.priorityLevel DESC")
    List<BloodRequest> findPendingRequestsSortedByPriority();

    long countByPriorityLevel(BloodRequest.PriorityLevel priority);
}
