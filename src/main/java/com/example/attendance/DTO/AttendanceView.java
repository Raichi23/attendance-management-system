package com.example.attendance.DTO;

import java.time.LocalDate;
/**
 * 勤怠一覧画面に表示するためのDTO
 * Entityをそのまま画面に渡さないために使用
 */
public class AttendanceView {

    private Long id; 
    /** 勤務日 */
    private LocalDate date;

    /** システム計算時間（表示用文字列） */
    private String systemTime;

    /** 調整時間（分） */
    private Integer adjustMinutes;

    /** 最終的な勤務時間（表示用文字列） */
    private String totalTime;

    public AttendanceView(
            Long id,
            LocalDate date,
            String systemTime,
            Integer adjustMinutes,
            String totalTime
    ) {
        this.id = id;
        this.date = date;
        this.systemTime = systemTime;
        this.adjustMinutes = adjustMinutes;
        this.totalTime = totalTime;
    }
    public Long getId() {
        return id;
    }
    public LocalDate getDate() {
        return date;
    }

    public String getSystemTime() {
        return systemTime;
    }

    public Integer getAdjustMinutes() {
        return adjustMinutes;
    }

    public String getTotalTime() {
        return totalTime;
    }
}
