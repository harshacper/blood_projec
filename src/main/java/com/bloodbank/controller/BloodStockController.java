package com.bloodbank.controller;

import com.bloodbank.entity.BloodStock;
import com.bloodbank.service.BloodStockService;
import com.bloodbank.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/blood-stock")
@RequiredArgsConstructor
public class BloodStockController {

    private final BloodStockService bloodStockService;
    private final NotificationService notificationService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("stocks", bloodStockService.findAll());
        model.addAttribute("totalUnits", bloodStockService.getTotalUnits());
        model.addAttribute("lowStockItems", bloodStockService.getLowStockItems());
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "blood-stock/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("bloodStock", new BloodStock());
        model.addAttribute("bloodGroups", new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "blood-stock/add";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute BloodStock bloodStock, RedirectAttributes redirectAttributes) {
        try {
            bloodStockService.save(bloodStock);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Blood stock updated for " + bloodStock.getBloodGroup());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/blood-stock";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("bloodStock", bloodStockService.findById(id));
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "blood-stock/edit";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @ModelAttribute BloodStock bloodStock,
                       RedirectAttributes redirectAttributes) {
        try {
            bloodStockService.update(id, bloodStock);
            redirectAttributes.addFlashAttribute("successMessage", "Blood stock updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/blood-stock";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bloodStockService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Blood stock entry deleted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/blood-stock";
    }
}
