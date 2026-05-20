package com.bloodbank.controller;

import com.bloodbank.dto.AdminDTO;
import com.bloodbank.service.AdminService;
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
@RequestMapping("/admin-users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminService adminService;
    private final NotificationService notificationService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<AdminDTO> adminsPage = keyword.isEmpty()
                ? adminService.findAll(pageable)
                : adminService.search(keyword, pageable);

        model.addAttribute("adminsPage", adminsPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "admin-users/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("admin", new AdminDTO());
        model.addAttribute("roles", new String[]{"ROLE_ADMIN", "ROLE_SUPER_ADMIN", "ROLE_MODERATOR"});
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "admin-users/add";
    }

    @PostMapping("/add")
    public String save(@Valid @ModelAttribute("admin") AdminDTO adminDTO,
                       BindingResult bindingResult,
                       RedirectAttributes redirectAttributes,
                       Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", new String[]{"ROLE_ADMIN", "ROLE_SUPER_ADMIN", "ROLE_MODERATOR"});
            model.addAttribute("unreadCount", notificationService.countUnread());
            return "admin-users/add";
        }

        try {
            adminService.save(adminDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Admin user '" + adminDTO.getUsername() + "' created successfully!");
            return "redirect:/admin-users";
        } catch (Exception e) {
            bindingResult.rejectValue(null, "error", e.getMessage());
            model.addAttribute("roles", new String[]{"ROLE_ADMIN", "ROLE_SUPER_ADMIN", "ROLE_MODERATOR"});
            model.addAttribute("unreadCount", notificationService.countUnread());
            return "admin-users/add";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        AdminDTO admin = adminService.findById(id);
        model.addAttribute("admin", admin);
        model.addAttribute("roles", new String[]{"ROLE_ADMIN", "ROLE_SUPER_ADMIN", "ROLE_MODERATOR"});
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "admin-users/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                        @Valid @ModelAttribute("admin") AdminDTO adminDTO,
                        BindingResult bindingResult,
                        RedirectAttributes redirectAttributes,
                        Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", new String[]{"ROLE_ADMIN", "ROLE_SUPER_ADMIN", "ROLE_MODERATOR"});
            model.addAttribute("unreadCount", notificationService.countUnread());
            return "admin-users/edit";
        }

        try {
            adminService.update(id, adminDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Admin user '" + adminDTO.getUsername() + "' updated successfully!");
            return "redirect:/admin-users";
        } catch (Exception e) {
            bindingResult.rejectValue(null, "error", e.getMessage());
            model.addAttribute("roles", new String[]{"ROLE_ADMIN", "ROLE_SUPER_ADMIN", "ROLE_MODERATOR"});
            model.addAttribute("unreadCount", notificationService.countUnread());
            return "admin-users/edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            adminService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Admin user deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin-users";
    }

    @GetMapping("/{id}/detail")
    public String detail(@PathVariable Long id, Model model) {
        AdminDTO admin = adminService.findById(id);
        model.addAttribute("admin", admin);
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "admin-users/detail";
    }
}
