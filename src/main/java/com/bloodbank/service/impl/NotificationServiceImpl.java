package com.bloodbank.service.impl;

import com.bloodbank.entity.Notification;
import com.bloodbank.entity.Student;
import com.bloodbank.repository.BloodStockRepository;
import com.bloodbank.repository.NotificationRepository;
import com.bloodbank.repository.StudentRepository;
import com.bloodbank.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final BloodStockRepository bloodStockRepository;
    private final StudentRepository studentRepository;

    @Override
    public Notification save(String title, String message, Notification.NotificationType type) {
        Notification notification = Notification.builder()
                .title(title)
                .message(message)
                .type(type)
                .status(Notification.NotificationStatus.UNREAD)
                .build();
        return notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> findAll() {
        return notificationRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notification> findUnread() {
        return notificationRepository.findByStatusOrderByCreatedAtDesc(Notification.NotificationStatus.UNREAD);
    }

    @Override
    public void markAsRead(Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setStatus(Notification.NotificationStatus.READ);
            notificationRepository.save(n);
        });
    }

    @Override
    public void markAllAsRead() {
        List<Notification> unread = findUnread();
        unread.forEach(n -> n.setStatus(Notification.NotificationStatus.READ));
        notificationRepository.saveAll(unread);
    }

    @Override
    public void delete(Long id) {
        notificationRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread() {
        return notificationRepository.countByStatus(Notification.NotificationStatus.UNREAD);
    }

    @Override
    @Scheduled(cron = "0 0 8 * * *") // Every day at 8 AM
    public void checkAndCreateLowStockAlerts() {
        log.info("Checking blood stock levels...");
        bloodStockRepository.findLowStockItems().forEach(stock -> {
            save(
                "⚠️ Low Blood Stock: " + stock.getBloodGroup(),
                "Blood group " + stock.getBloodGroup() + " is running low with only " + stock.getAvailableUnits() + " units available. Please arrange donations immediately.",
                Notification.NotificationType.LOW_STOCK
            );
        });
    }

    @Override
    @Scheduled(cron = "0 0 9 * * *") // Every day at 9 AM
    public void checkAndCreateEligibilityReminders() {
        log.info("Checking eligibility reminders...");
        LocalDate ninetyDaysAgo = LocalDate.now().minusDays(90);
        List<Student> eligible = studentRepository.findDonorsEligibleAfterDate(ninetyDaysAgo);
        eligible.forEach(student -> {
            save(
                "💉 Donation Reminder: " + student.getName(),
                student.getName() + " (" + student.getBloodGroup() + ") is now eligible to donate blood again. Last donation was on " + student.getLastDonationDate(),
                Notification.NotificationType.ELIGIBILITY_REMINDER
            );
        });
    }
}
