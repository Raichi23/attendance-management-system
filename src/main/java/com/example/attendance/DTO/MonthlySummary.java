package com.example.attendance.DTO;

import java.time.LocalDate;

import org.springframework.cglib.core.Local;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 月次サマリ表示用DTO
 */
@Data
@AllArgsConstructor
public class MonthlySummary {

    private int workDays;          // 勤務日数
    private long totalWorkMinutes; // 総労働時間（分）
    private long overtimeMinutes;  // 残業時間（分）
    private int paidLeaveDays;     // 有給取得日数

    private long nightWorkMinutes;         // 深夜勤務時間
    private long holidayWorkMinutes;       // 休出勤務時間
    private long holidayNightWorkMinutes;  // 休出深夜時間
    
    private LocalDate start;
    private LocalDate end;
    private int closingDay;

}
