package com.bloodbank.controller;

import com.bloodbank.dto.DonationDTO;
import com.bloodbank.service.DonationService;
import com.bloodbank.service.NotificationService;
import com.bloodbank.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/donations")
@RequiredArgsConstructor
public class DonationController {

    private final DonationService donationService;
    private final StudentService studentService;
    private final NotificationService notificationService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("donationDate").descending());
        model.addAttribute("donationsPage", donationService.findAll(pageable));
        model.addAttribute("totalDonations", donationService.countTotal());
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "donations/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("donation", new DonationDTO());
        model.addAttribute("eligibleStudents", studentService.findAll()
                .stream().filter(s -> Boolean.TRUE.equals(s.getEligibleStatus())).toList());
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "donations/add";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("donation") DonationDTO dto,
                      BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("eligibleStudents", studentService.findAll()
                    .stream().filter(s -> Boolean.TRUE.equals(s.getEligibleStatus())).toList());
            return "donations/add";
        }
        try {
            donationService.save(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Donation recorded successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/donations";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        donationService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Donation record deleted.");
        return "redirect:/donations";
    }
}
