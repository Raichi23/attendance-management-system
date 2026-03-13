package com.example.attendance.controller;

import com.example.attendance.entity.LeaveStatus;
import com.example.attendance.service.PaidLeaveService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/admin")
// @PreAuthorize("hasAuthority('ADMIN')")
public class AdminLeaveController {

    private final PaidLeaveService service;

    public AdminLeaveController(PaidLeaveService service) {
        this.service = service;
    }

    @GetMapping("/leaves")
    public String showPending(Model model) {
        model.addAttribute("leaves",
                service.findByStatus(LeaveStatus.PENDING));
        return "admin/leave-list";
    }

    @PostMapping("/leaves/{id}/approve")
    public String approve(@PathVariable Long id,Authentication authentication,RedirectAttributes redirectAttributes) {
            try {
                service.approve(id,
                authentication.getName());

        } catch (IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
            );

            return "redirect:/admin/leaves";
        }
        return "redirect:/admin/leaves";
    }

    @PostMapping("/leaves/{id}/reject")
    public String reject(@PathVariable Long id,
                        Authentication authentication,
                        RedirectAttributes redirectAttributes) {

        try {
            service.reject(id, authentication.getName());
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/leaves";
    }
}