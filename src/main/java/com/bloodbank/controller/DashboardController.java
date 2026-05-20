package com.bloodbank.controller;

import com.bloodbank.service.AIService;
import com.bloodbank.service.DashboardService;
import com.bloodbank.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.fasterxml.jackson.databind.ObjectMapper;

@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final NotificationService notificationService;
    private final AIService aiService;

    @GetMapping
    public String dashboard(Model model) {
        var stats = dashboardService.getDashboardStats();
        model.addAttribute("stats", stats);
        model.addAttribute("unreadCount", notificationService.countUnread());
        model.addAttribute("predictions", aiService.predictBloodAvailability());
        model.addAttribute("emergencyAnalysis", aiService.getEmergencyPriorityAnalysis());

        // Serialize maps to JSON for Chart.js
        try {
            ObjectMapper mapper = new ObjectMapper();
            model.addAttribute("bloodStockJson", mapper.writeValueAsString(stats.getBloodStockByGroup()));
            model.addAttribute("monthlyDonationsJson", mapper.writeValueAsString(stats.getDonationsByMonth()));
            model.addAttribute("requestsByGroupJson", mapper.writeValueAsString(stats.getRequestsByBloodGroup()));
            model.addAttribute("studentsByGroupJson", mapper.writeValueAsString(stats.getStudentsByBloodGroup()));
        } catch (Exception e) {
            model.addAttribute("bloodStockJson", "{}");
            model.addAttribute("monthlyDonationsJson", "{}");
            model.addAttribute("requestsByGroupJson", "{}");
            model.addAttribute("studentsByGroupJson", "{}");
        }

        return "dashboard/index";
    }
}
