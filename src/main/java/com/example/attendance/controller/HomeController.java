package com.example.attendance.controller;

import java.security.Principal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.example.attendance.DTO.MonthlySummary;
import com.example.attendance.entity.Attendance;
import com.example.attendance.entity.LeaveStatus;
import com.example.attendance.entity.PaidLeaveRequest;
import com.example.attendance.repository.PaidLeaveRequestRepository;
import com.example.attendance.service.AttendanceService;
import com.example.attendance.service.PaidLeaveService;

@Controller
public class HomeController {

    private final AttendanceService service;
    private final PaidLeaveService  paidLeaveService;
    private final PaidLeaveRequestRepository paidLeaveRequestRepository;

    public HomeController(AttendanceService service,PaidLeaveService paidLeaveService,PaidLeaveRequestRepository paidLeaveRequestRepository) {
        this.service = service;
        this.paidLeaveService = paidLeaveService;
        this.paidLeaveRequestRepository = paidLeaveRequestRepository;
    }

    /**
     * 分を「○時間○分」に変換するメソッド
     */
    private String formatMinutes(long minutes) {

        long hours = minutes / 60;
        long remainMinutes = minutes % 60;

        return hours + "時間" + remainMinutes + "分";
    }

    /**
     * ホーム画面表示
     * ・ログインチェック
     * ・出勤中かどうか判定
     * ・表示用勤怠データを取得
     */
    @GetMapping("/home")
    public String home(
            @RequestParam(required = false) String yearMonth,
            @RequestParam(defaultValue = "0") int leavePage,
            Principal principal,
            Model model) {

        // セッションからログインユーザーID取得
        if (principal == null) {
            return "redirect:/login";
        }
        String userId = principal.getName(); // ← ログイン中ユーザー


            // 未選択なら今月
        if (yearMonth == null || yearMonth.isEmpty()) {
            yearMonth = java.time.YearMonth.now().toString();
        }

        java.time.YearMonth ym = java.time.YearMonth.parse(yearMonth);

        // 出勤中の勤怠データ（endTime が null）
        Optional<Attendance> workingOpt =
            service.findWorkingAttendance(userId);

        // 出勤中かどうか（画面制御用）
        model.addAttribute("working", workingOpt.isPresent());

        // 画面に表示する勤怠データ
        Attendance attendance = workingOpt
            .orElseGet(() ->
                service.getLatestAttendance(userId).orElse(null)
            );

        model.addAttribute("attendance", attendance);

        //有給残日数
        double remainingDays = paidLeaveService.calculateRemainingDays(userId);
        model.addAttribute("remainingDays", remainingDays);

        // 退勤済みの場合のみ勤務時間を計算
        if (attendance != null && attendance.getEndTime() != null) {
            Duration d = service.calcRawDuration(attendance);
            model.addAttribute(
                "workTime",
                d.toHours() + "時間" + (d.toMinutes() % 60) + "分"
            );
        }

         // 月次サマリ取得
        MonthlySummary summary = service.getMonthlySummary(userId,ym);

            // 分 → 時間表記に変換
        String totalWorkTime =
                formatMinutes(summary.getTotalWorkMinutes());

        String overtime =
                formatMinutes(summary.getOvertimeMinutes());
        String NightWorkTime = 
                formatMinutes(summary.getNightWorkMinutes());
        String holidayWorkMinutes = 
                formatMinutes(summary.getHolidayWorkMinutes());
        String holidayNightWorkMinutes = 
                formatMinutes(summary.getHolidayNightWorkMinutes());                
        
        LocalDate start = summary.getStart();
        LocalDate end = summary.getEnd();

        int closingDay = summary.getClosingDay();


        Pageable pageable = PageRequest.of(leavePage, 5);
        Page<PaidLeaveRequest> leaveHistoryPage =
                paidLeaveService.findLeaveHistoryPage(userId, pageable);

        model.addAttribute("leaveHistoryPage", leaveHistoryPage);
        model.addAttribute("myLeaves", leaveHistoryPage.getContent());
        model.addAttribute("currentLeavePage", leavePage);
        model.addAttribute("totalLeavePages", leaveHistoryPage.getTotalPages());

        // 画面に渡す
        model.addAttribute("summary", summary);
        model.addAttribute("totalWorkTime", totalWorkTime);
        model.addAttribute("overtimeTime", overtime);
        model.addAttribute("nightWorkTime", NightWorkTime);
        model.addAttribute("holidayWorkMinutes", holidayWorkMinutes);
        model.addAttribute("holidayNightWorkMinutes", holidayNightWorkMinutes);
        model.addAttribute("selectedYearMonth", yearMonth);
        model.addAttribute("userId", userId);
        model.addAttribute("closingStart", start);
        model.addAttribute("closingEnd", end);
        model.addAttribute("closingDay", closingDay);

        return "home";
    }

    @PostMapping("/leave/cancel/{id}")
    public String cancelLeave(@PathVariable Long id,
                            Authentication authentication) {


        PaidLeaveRequest leave =
                paidLeaveRequestRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("申請が存在しません"));

        //自分の申請かチェック
        if (!leave.getUserId().equals(authentication.getName())) {
            throw new RuntimeException("不正アクセス");
        }
        
        // PENDING のみ取消可能
        if (leave.getStatus() == LeaveStatus.PENDING) {
            leave.setStatus(LeaveStatus.CANCELLED);
            leave.setApprovedBy(null); // 念のためクリア
            paidLeaveRequestRepository.save(leave);
        }

        return "redirect:/home";
    }
}
