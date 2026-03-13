package com.example.attendance.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.attendance.service.PaidLeaveService;

import jakarta.validation.Valid;

import com.example.attendance.entity.PaidLeaveRequest;

@Controller
@RequestMapping("/leave")
public class PaidLeaveController {
    // private final PaidLeaveRequestRepository repository;

    // 申請画面表示
    @GetMapping("/apply")
    public String showForm(Model model, Principal principal) {

        model.addAttribute("paidLeaveRequest", new PaidLeaveRequest());

        String userId = principal.getName();

        // 現在の有給残日数
        double remainingDays = service.calculateRemainingDays(userId);
        model.addAttribute("remainingDays", remainingDays);

        return "paid-leave";
    }

        private final PaidLeaveService service;

    public PaidLeaveController(PaidLeaveService service) {
        this.service = service;
    }

    @PostMapping("/apply")
    public String apply(
        @Valid @ModelAttribute("paidLeaveRequest") PaidLeaveRequest request,
        BindingResult result,
        Principal principal,
        RedirectAttributes redirectAttributes,
        Model model
    ) {
        if (result.hasErrors()) {
            String userId = principal.getName();
            model.addAttribute("remainingDays", service.calculateRemainingDays(userId));
            return "paid-leave";
        }

        String userId = principal.getName();

        try {
            service.apply(userId, request);
            redirectAttributes.addFlashAttribute("message", "有給申請を登録しました");
            return "redirect:/home";

        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("paidLeaveRequest", request);
            return "redirect:/leave/apply";
        }
    }
}
