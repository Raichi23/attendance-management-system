package com.example.attendance.controller;

import com.example.attendance.DTO.AttendanceAdjustForm;
import com.example.attendance.DTO.AttendanceRow;
import com.example.attendance.DTO.ClosingPeriod;
import com.example.attendance.service.AttendanceService;
import com.example.attendance.service.CheckInResult;
import com.example.attendance.service.CheckOutResult;

import java.security.Principal;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
public class AttendanceController {

    private final AttendanceService service;

    public AttendanceController(AttendanceService service) {
        this.service = service;
    }

    //----------------------------------
    //打刻系
    //----------------------------------
    /**
     * 有給申請関連の業務ロジックをまとめたサービス。
     *
     * 主な責務:
     * - 有給申請の入力チェックと登録
     * - 残日数計算
     * - 承認 / 却下処理
     * - 表示用の申請履歴取得
     *
     * 備考:
     * - 承認待ち(PENDING)も仮押さえとして残日数計算に含める
     * - 付与日数は現状デモ用の暫定値を自動生成している
     */
   @PostMapping("/attendance/checkIn")
    public String checkIn(
        Principal principal,
        RedirectAttributes redirectAttributes) {

        // ログイン確認
        if (principal == null) {
            return "redirect:/login";
        }

        String userId = principal.getName();

        // Serviceに処理を任せる
        CheckInResult result = service.checkIn(userId);

        // 結果によってメッセージ変更
        if (result == CheckInResult.ALREADY_WORKING) {
            redirectAttributes.addFlashAttribute(
                    "message", "本日はすでに出勤済みです");
        } else {
            redirectAttributes.addFlashAttribute(
                    "message", "出勤しました");
        }

        return "redirect:/home";
    }

    @PostMapping("/attendance/break/start")
    public String startBreak(Principal principal, RedirectAttributes ra) {
        if (principal == null) {
            return "redirect:/login";
        }
        try {
            service.startBreak(principal.getName());
            ra.addFlashAttribute("message", "休憩を開始しました");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/home";
    }

    @PostMapping("/attendance/break/end")
    public String endBreak(Principal principal, RedirectAttributes ra) {
        if (principal == null) {
            return "redirect:/login";
        }
        try {
            service.endBreak(principal.getName());
            ra.addFlashAttribute("message", "休憩を終了しました");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/home";
    }

    @PostMapping("/attendance/outing/start")
    public String startOuting(Principal principal, RedirectAttributes ra) {
        if (principal == null) {
            return "redirect:/login";
        }
        try {
            service.startOuting(principal.getName());
            ra.addFlashAttribute("message", "外出しました");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/home";
    }
    
    @PostMapping("/attendance/outing/end")
    public String endOuting(Principal principal, RedirectAttributes ra) {
        if (principal == null) {
            return "redirect:/login";
        }
        try {
            service.endOuting(principal.getName());
            ra.addFlashAttribute("message", "戻りました");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/home";
    }
    
    //退勤処理
    @PostMapping("/attendance/checkOut")
    public String checkOut(Principal principal, RedirectAttributes ra) {

        if (principal == null) {
            return "redirect:/login";
        }

        String userId = principal.getName();
        CheckOutResult result = service.checkOut(userId);

        switch (result) {
            case SUCCESS -> ra.addFlashAttribute("message", "退勤しました");
            case NOT_WORKING -> ra.addFlashAttribute("errorMessage", "まだ出勤していません");
            case ALREADY_CHECKED_OUT -> ra.addFlashAttribute("errorMessage", "本日はすでに退勤済みです");
            case ON_BREAK -> ra.addFlashAttribute("errorMessage", "休憩中は退勤できません");
            case OUTING -> ra.addFlashAttribute("errorMessage", "外出中は退勤できません");
        }

        return "redirect:/home";
    }

    //----------------------------------
    //一覧・集計系
    //----------------------------------
    /**
     * 勤怠一覧画面表示
     */
    @GetMapping("/attendance/list")
    public String attendanceList(
            @RequestParam(required = false) String yearMonth,
            Principal principal,
            Model model) {

        if (yearMonth == null) {
            yearMonth = YearMonth.now().toString();
        }

        YearMonth ym = YearMonth.parse(yearMonth);

        List<AttendanceRow> rows =
                service.getMonthlyRows(
                        principal.getName(),
                        ym
                );

        ClosingPeriod period = service.getClosingPeriodForUser(principal.getName(),ym);

        model.addAttribute("rows", rows);
        model.addAttribute("selectedYearMonth", yearMonth);
        model.addAttribute("closingStart", period.getStartDate());
        model.addAttribute("closingEnd", period.getEndDate());
        return "attendance-list";
    }

    //----------------------------------
    //修正履歴系
    //----------------------------------
    @GetMapping("/attendance/edit-history")
    public String editHistory(Principal principal, Model model) {

        if (principal == null) {
            return "redirect:/login";
        }

        String userId = principal.getName();

        model.addAttribute("histories", service.getEditHistories(userId));

        return "attendance-edit-history";
    }
    
    /**
    * 調整時間更新処理
    */
    @PostMapping("/attendance/adjust")
    public String updateAdjust(
            Principal principal,
            @ModelAttribute AttendanceAdjustForm form,
            RedirectAttributes ra
    ) {
        if (principal == null) {
            return "redirect:/login";
        }

        try {
            String userId = principal.getName();

            // 今は本人の勤怠を本人が修正する想定
            service.updateAttendanceRecord(userId, userId, form);

            ra.addFlashAttribute("message", "勤怠を修正しました");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/attendance/list";
    }
}
