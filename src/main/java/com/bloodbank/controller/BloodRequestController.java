package com.bloodbank.controller;

import com.bloodbank.dto.BloodRequestDTO;
import com.bloodbank.entity.BloodRequest;
import com.bloodbank.service.BloodRequestService;
import com.bloodbank.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/blood-requests")
@RequiredArgsConstructor
public class BloodRequestController {

    private final BloodRequestService bloodRequestService;
    private final NotificationService notificationService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String status,
                       Model model) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<BloodRequestDTO> requestsPage;
        if (status != null && !status.isEmpty()) {
            requestsPage = bloodRequestService.findAll(pageable); // filtered in view
        } else {
            requestsPage = bloodRequestService.findAll(pageable);
        }

        model.addAttribute("requestsPage", requestsPage);
        model.addAttribute("prioritizedPending", bloodRequestService.getPendingPrioritized());
        model.addAttribute("pendingCount", bloodRequestService.countByStatus(BloodRequest.Status.PENDING));
        model.addAttribute("approvedCount", bloodRequestService.countByStatus(BloodRequest.Status.APPROVED));
        model.addAttribute("rejectedCount", bloodRequestService.countByStatus(BloodRequest.Status.REJECTED));
        model.addAttribute("unreadCount", notificationService.countUnread());
        model.addAttribute("statusFilter", status);
        return "blood-requests/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("request", new BloodRequestDTO());
        model.addAttribute("bloodGroups", new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        model.addAttribute("priorities", BloodRequest.PriorityLevel.values());
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "blood-requests/add";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("request") BloodRequestDTO dto,
                      BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("bloodGroups", new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
            model.addAttribute("priorities", BloodRequest.PriorityLevel.values());
            return "blood-requests/add";
        }
        try {
            bloodRequestService.save(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Blood request submitted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/blood-requests";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bloodRequestService.approve(id);
            redirectAttributes.addFlashAttribute("successMessage", "Blood request approved! Stock deducted.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/blood-requests";
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        bloodRequestService.reject(id);
        redirectAttributes.addFlashAttribute("successMessage", "Blood request rejected.");
        return "redirect:/blood-requests";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        bloodRequestService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Blood request deleted.");
        return "redirect:/blood-requests";
    }
}
