package com.example.attendance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 勤怠修正履歴
 * 誰が・いつ・どの勤怠を・どう修正したかを保持する
 */
@Entity
@Table(name = "attendance_edit_history")
@Getter
@Setter
public class AttendanceEditHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 修正対象の勤怠ID
    @Column(nullable = false)
    private Long attendanceId;

    // 修正対象ユーザー
    @Column(nullable = false)
    private String targetUserId;

    // 修正対象日
    @Column(nullable = false)
    private LocalDate workDate;

    // 修正した人
    @Column(nullable = false)
    private String editedBy;

    // 修正日時
    @Column(nullable = false)
    private LocalDateTime editedAt;

    // 修正前 出勤
    private LocalDateTime beforeAdjustedStartTime;

    // 修正前 退勤
    private LocalDateTime beforeAdjustedEndTime;

    // 修正後 出勤
    private LocalDateTime afterAdjustedStartTime;

    // 修正後 退勤
    private LocalDateTime afterAdjustedEndTime;

    // 修正前 調整分
    private Integer beforeAdjustMinutes;

    // 修正後 調整分
    private Integer afterAdjustMinutes;

    // 修正理由
    private String adjustReason;
}