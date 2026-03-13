package com.example.attendance.controller;

import com.example.attendance.DTO.UserCreateForm;
import com.example.attendance.repository.WorkScheduleRepository;
import com.example.attendance.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 管理者用のユーザー管理コントローラー
 */
@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;
    private final WorkScheduleRepository workScheduleRepository;

    public AdminUserController(
            UserService userService,
            WorkScheduleRepository workScheduleRepository
    ) {
        this.userService = userService;
        this.workScheduleRepository = workScheduleRepository;
    }

    /**
     * ユーザー一覧
     */
    @GetMapping
    public String userList(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        return "admin/user-list";
    }

    /**
     * ユーザー追加画面表示
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {

        if (!model.containsAttribute("userCreateForm")) {
            model.addAttribute("userCreateForm", new UserCreateForm());
        }

        model.addAttribute("workSchedules", workScheduleRepository.findAll());

        return "admin/user-create";
    }

    /**
     * ユーザー追加実行
     */
    @PostMapping("/new")
    public String createUser(
            @Valid UserCreateForm userCreateForm,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (result.hasErrors()) {
            model.addAttribute("workSchedules", workScheduleRepository.findAll());
            return "admin/user-create";
        }

        try {
            userService.createUser(userCreateForm);
            redirectAttributes.addFlashAttribute("message", "ユーザーを追加しました");
            return "redirect:/admin/users/new";
        } catch (IllegalStateException e) {
            model.addAttribute("workSchedules", workScheduleRepository.findAll());
            model.addAttribute("errorMessage", e.getMessage());
            return "admin/user-create";
        }
    }
}