package com.example.attendance.controller;

import com.example.attendance.DTO.PasswordChangeForm;
import com.example.attendance.DTO.UserProfileForm;
import com.example.attendance.entity.User;
import com.example.attendance.service.UserService;
import jakarta.validation.Valid;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * ログインユーザー自身のアカウント操作用コントローラー
 */
@Controller
public class AccountController {

    private final UserService userService;

    public AccountController(UserService userService) {
        this.userService = userService;
    }

    /**
     * プロフィール編集画面
     */
    @GetMapping("/account/profile")
    public String profile(Model model, Principal principal) {

        User user = userService.findByUserId(principal.getName());

        if (!model.containsAttribute("userProfileForm")) {
            UserProfileForm form = new UserProfileForm();
            if (user.getWorkSchedule() != null) {
                form.setWorkScheduleId(user.getWorkSchedule().getId());
            }
            form.setClosingDay(user.getClosingDay());
            model.addAttribute("userProfileForm", form);
        }

        model.addAttribute("loginUser", user);
        model.addAttribute("workSchedules", userService.findAllWorkSchedules());

        return "account/profile";
    }

    /**
     * プロフィール更新
     */
    @PostMapping("/account/profile")
    public String updateProfile(
            @Valid UserProfileForm userProfileForm,
            BindingResult result,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("loginUser", userService.findByUserId(principal.getName()));
            model.addAttribute("workSchedules", userService.findAllWorkSchedules());
            return "account/profile";
        }

        try {
            userService.updateProfile(
                    principal.getName(),
                    userProfileForm.getWorkScheduleId(),
                    userProfileForm.getClosingDay()
            );
            redirectAttributes.addFlashAttribute("message", "プロフィールを更新しました");
            return "redirect:/account/profile";
        } catch (IllegalStateException e) {
            model.addAttribute("loginUser", userService.findByUserId(principal.getName()));
            model.addAttribute("workSchedules", userService.findAllWorkSchedules());
            model.addAttribute("errorMessage", e.getMessage());
            return "account/profile";
        }
    }

    /**
     * パスワード変更画面
     */
    @GetMapping("/account/password")
    public String password(Model model) {
        if (!model.containsAttribute("passwordChangeForm")) {
            model.addAttribute("passwordChangeForm", new PasswordChangeForm());
        }
        return "account/password";
    }

    /**
     * パスワード変更
     */
    @PostMapping("/account/password")
    public String changePassword(
            @Valid PasswordChangeForm passwordChangeForm,
            BindingResult result,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            return "account/password";
        }

        try {
            userService.changePassword(
                    principal.getName(),
                    passwordChangeForm.getCurrentPassword(),
                    passwordChangeForm.getNewPassword(),
                    passwordChangeForm.getConfirmPassword()
            );
            redirectAttributes.addFlashAttribute("message", "パスワードを変更しました");
            return "redirect:/account/password";
        } catch (IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "account/password";
        }
    }
}