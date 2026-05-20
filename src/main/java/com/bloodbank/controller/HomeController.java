package com.bloodbank.controller;

import com.bloodbank.service.BloodStockService;
import com.bloodbank.service.NotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final BloodStockService bloodStockService;
    private final NotificationService notificationService;

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("bloodStocks", bloodStockService.findAll());
        model.addAttribute("totalUnits", bloodStockService.getTotalUnits());
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/403";
    }
}
