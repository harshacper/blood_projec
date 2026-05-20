package com.bloodbank.controller;

import com.bloodbank.dto.StudentDTO;
import com.bloodbank.repository.CourseRepository;
import com.bloodbank.service.NotificationService;
import com.bloodbank.service.StudentService;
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
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    private final CourseRepository courseRepository;
    private final NotificationService notificationService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<StudentDTO> studentsPage = keyword.isEmpty()
                ? studentService.findAll(pageable)
                : studentService.search(keyword, pageable);

        model.addAttribute("studentsPage", studentsPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "students/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("student", new StudentDTO());
        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("bloodGroups", new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "students/add";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("student") StudentDTO studentDTO,
                      BindingResult result,
                      Model model,
                      RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("courses", courseRepository.findAll());
            model.addAttribute("bloodGroups", new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
            return "students/add";
        }
        try {
            studentService.save(studentDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Student registered successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/students";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.findById(id));
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "students/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.findById(id));
        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("bloodGroups", new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "students/edit";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("student") StudentDTO studentDTO,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("courses", courseRepository.findAll());
            model.addAttribute("bloodGroups", new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
            return "students/edit";
        }
        try {
            studentService.update(id, studentDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Student updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/students";
    }

    @GetMapping("/{id}/delete")
    public String deleteConfirm(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.findById(id));
        model.addAttribute("unreadCount", notificationService.countUnread());
        return "students/delete";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            studentService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Student deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/students";
    }
}
