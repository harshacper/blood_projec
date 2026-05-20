package com.bloodbank.config;

import com.bloodbank.entity.*;
import com.bloodbank.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final CourseRepository courseRepository;
    private final BloodStockRepository bloodStockRepository;
    private final StudentRepository studentRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final DonationRepository donationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("Initializing seed data...");
        initAdmin();
        initCourses();
        initBloodStock();
        initStudents();
        initBloodRequests();
        initDonations();
        log.info("Seed data initialization complete.");
    }

    private void initAdmin() {
        if (!adminRepository.existsByUsername("admin")) {
            adminRepository.save(Admin.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@bloodbank.com")
                    .role("ROLE_ADMIN")
                    .enabled(true)
                    .build());
            log.info("Admin user created: admin / admin123");
        }
    }

    private void initCourses() {
        if (courseRepository.count() == 0) {
            courseRepository.save(Course.builder().name("B.Tech Computer Science").duration("4 Years").build());
            courseRepository.save(Course.builder().name("B.Tech Electronics").duration("4 Years").build());
            courseRepository.save(Course.builder().name("B.Tech Mechanical").duration("4 Years").build());
            courseRepository.save(Course.builder().name("B.Tech Civil").duration("4 Years").build());
            courseRepository.save(Course.builder().name("M.Tech Computer Science").duration("2 Years").build());
            courseRepository.save(Course.builder().name("BCA").duration("3 Years").build());
            courseRepository.save(Course.builder().name("MCA").duration("2 Years").build());
            courseRepository.save(Course.builder().name("MBA").duration("2 Years").build());
            log.info("Courses initialized.");
        }
    }

    private void initBloodStock() {
        if (bloodStockRepository.count() == 0) {
            String[][] stocks = {
                {"A+", "25"}, {"A-", "8"}, {"B+", "30"}, {"B-", "4"},
                {"AB+", "12"}, {"AB-", "3"}, {"O+", "35"}, {"O-", "6"}
            };
            for (String[] s : stocks) {
                bloodStockRepository.save(BloodStock.builder()
                        .bloodGroup(s[0]).availableUnits(Integer.parseInt(s[1])).build());
            }
            log.info("Blood stock initialized.");
        }
    }

    private void initStudents() {
        if (studentRepository.count() == 0) {
            Course cse = courseRepository.findByName("B.Tech Computer Science").orElse(null);
            Course ece = courseRepository.findByName("B.Tech Electronics").orElse(null);
            Course mech = courseRepository.findByName("B.Tech Mechanical").orElse(null);
            Course bca = courseRepository.findByName("BCA").orElse(null);

            Student[] students = {
                buildStudent("Arjun Sharma", "arjun@college.edu", "9876543210", cse, "1999-03-15", "O+", LocalDate.now().minusDays(120)),
                buildStudent("Priya Patel", "priya@college.edu", "9876543211", cse, "2000-06-22", "A+", null),
                buildStudent("Rahul Kumar", "rahul@college.edu", "9876543212", ece, "1999-11-10", "B+", LocalDate.now().minusDays(45)),
                buildStudent("Anjali Singh", "anjali@college.edu", "9876543213", ece, "2001-01-05", "AB+", null),
                buildStudent("Vikram Reddy", "vikram@college.edu", "9876543214", mech, "2000-08-18", "O-", LocalDate.now().minusDays(95)),
                buildStudent("Sneha Nair", "sneha@college.edu", "9876543215", bca, "2001-04-12", "A-", null),
                buildStudent("Rohan Mehta", "rohan@college.edu", "9876543216", cse, "2000-12-30", "B-", LocalDate.now().minusDays(200)),
                buildStudent("Deepa Krishnan", "deepa@college.edu", "9876543217", ece, "1999-07-25", "AB-", null),
                buildStudent("Aditya Rao", "aditya@college.edu", "9876543218", mech, "2001-09-08", "O+", LocalDate.now().minusDays(60)),
                buildStudent("Kavya Iyer", "kavya@college.edu", "9876543219", bca, "2000-02-14", "A+", LocalDate.now().minusDays(100)),
                buildStudent("Siddharth Joshi", "sid@college.edu", "9876543220", cse, "1999-05-20", "B+", null),
                buildStudent("Meera Thomas", "meera@college.edu", "9876543221", ece, "2001-11-03", "O+", LocalDate.now().minusDays(150)),
                buildStudent("Kiran Pillai", "kiran@college.edu", "9876543222", mech, "2000-03-17", "A-", null),
                buildStudent("Ananya Gupta", "ananya@college.edu", "9876543223", bca, "2001-08-28", "AB+", LocalDate.now().minusDays(92)),
                buildStudent("Rajesh Verma", "rajesh@college.edu", "9876543224", cse, "1998-10-11", "O-", null),
            };

            for (Student s : students) {
                s.calculateEligibility();
                studentRepository.save(s);
            }
            log.info("Sample students initialized.");
        }
    }

    private void initBloodRequests() {
        if (bloodRequestRepository.count() == 0) {
            bloodRequestRepository.save(BloodRequest.builder()
                    .patientName("Ram Prasad").bloodGroup("O+").unitsRequired(2)
                    .hospitalName("City Hospital").status(BloodRequest.Status.PENDING)
                    .priorityLevel(BloodRequest.PriorityLevel.HIGH).requestDate(LocalDate.now()).build());
            bloodRequestRepository.save(BloodRequest.builder()
                    .patientName("Sita Devi").bloodGroup("A+").unitsRequired(1)
                    .hospitalName("Apollo Hospital").status(BloodRequest.Status.APPROVED)
                    .priorityLevel(BloodRequest.PriorityLevel.MEDIUM).requestDate(LocalDate.now().minusDays(2)).build());
            bloodRequestRepository.save(BloodRequest.builder()
                    .patientName("Gopal Rao").bloodGroup("B-").unitsRequired(3)
                    .hospitalName("General Hospital").status(BloodRequest.Status.PENDING)
                    .priorityLevel(BloodRequest.PriorityLevel.CRITICAL).requestDate(LocalDate.now().minusDays(1)).build());
            bloodRequestRepository.save(BloodRequest.builder()
                    .patientName("Lakshmi Bai").bloodGroup("AB+").unitsRequired(2)
                    .hospitalName("St. Mary Hospital").status(BloodRequest.Status.REJECTED)
                    .priorityLevel(BloodRequest.PriorityLevel.LOW).requestDate(LocalDate.now().minusDays(5)).build());
            log.info("Sample blood requests initialized.");
        }
    }

    private void initDonations() {
        if (donationRepository.count() == 0) {
            studentRepository.findByBloodGroup("O+").stream().limit(3).forEach(student -> {
                if (student.getLastDonationDate() != null) {
                    Donation d = Donation.builder()
                            .donor(student)
                            .donationDate(student.getLastDonationDate())
                            .bloodGroup(student.getBloodGroup())
                            .unitsDonated(1)
                            .build();
                    donationRepository.save(d);
                }
            });
            log.info("Sample donations initialized.");
        }
    }

    private Student buildStudent(String name, String email, String phone, Course course,
                                  String dob, String bloodGroup, LocalDate lastDonation) {
        return Student.builder()
                .name(name).email(email).phone(phone).course(course)
                .dob(LocalDate.parse(dob)).bloodGroup(bloodGroup)
                .lastDonationDate(lastDonation).build();
    }
}
