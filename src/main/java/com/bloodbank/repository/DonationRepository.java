package com.bloodbank.repository;

import com.bloodbank.entity.Donation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {

    List<Donation> findByDonor_Id(Long donorId);

    List<Donation> findByBloodGroup(String bloodGroup);

    List<Donation> findByDonationDateBetween(LocalDate start, LocalDate end);

    @Query("SELECT d.bloodGroup, SUM(d.unitsDonated) FROM Donation d GROUP BY d.bloodGroup")
    List<Object[]> sumDonationsByBloodGroup();

    @Query("SELECT MONTH(d.donationDate), COUNT(d) FROM Donation d WHERE YEAR(d.donationDate) = :year GROUP BY MONTH(d.donationDate)")
    List<Object[]> countDonationsByMonth(@Param("year") int year);

    @Query("SELECT SUM(d.unitsDonated) FROM Donation d")
    Integer getTotalUnitsDonated();

    @Query("SELECT COUNT(DISTINCT d.donor.id) FROM Donation d")
    Long countDistinctDonors();
}
