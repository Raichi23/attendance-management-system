package com.example.attendance.entity;

/**
 * 勤怠区分
 */
public enum AttendanceStatus {
    WORKING,        //通常勤務
    PAID_LEAVE,     //有給
    ABSENT,         //欠勤
    ON_BREAK,    // 休憩中
    OUTING,      // 外出中
    FINISHED     // 退勤済
}
