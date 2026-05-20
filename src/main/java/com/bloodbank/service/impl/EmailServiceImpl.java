package com.bloodbank.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
public class EmailServiceImpl {

    // Optional: mail sender may not be configured
    private final Optional<JavaMailSender> mailSender;

    @Autowired
    public EmailServiceImpl(@Autowired(required = false) JavaMailSender mailSender) {
        this.mailSender = Optional.ofNullable(mailSender);
        if (this.mailSender.isEmpty()) {
            log.warn("JavaMailSender not configured — email notifications disabled.");
        }
    }

    @Async
    public void sendEmail(String to, String subject, String body) {
        if (mailSender.isEmpty()) {
            log.debug("Email skipped (mail not configured) — To: {}, Subject: {}", to, subject);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.get().send(message);
            log.info("Email sent to {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    @Async
    public void sendDonationReminder(String to, String donorName, String bloodGroup) {
        String subject = "Blood Donation Reminder - AI Blood Bank System";
        String body = String.format("""
                Dear %s,
                
                You are now eligible to donate blood again!
                Your blood group: %s
                
                Your donation can save up to 3 lives. Please visit our blood bank at your earliest convenience.
                
                Thank you for your contribution!
                
                AI Blood Bank & Student Management System
                """, donorName, bloodGroup);
        sendEmail(to, subject, body);
    }

    @Async
    public void sendLowStockAlert(String to, String bloodGroup, int units) {
        String subject = "⚠️ URGENT: Low Blood Stock Alert - " + bloodGroup;
        String body = String.format("""
                ALERT: Blood group %s is critically low!
                Available Units: %d
                
                Please arrange an emergency blood donation drive immediately.
                
                AI Blood Bank System - Automated Alert
                """, bloodGroup, units);
        sendEmail(to, subject, body);
    }
}
