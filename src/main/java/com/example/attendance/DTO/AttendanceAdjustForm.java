package com.example.attendance.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AttendanceAdjustForm {

    // 修正対象日
    private String workDate;

    private Long attendanceId;

    // 出勤時刻修正（datetime-local で受ける）
    private String adjustedStartTime;

    // 退勤時刻修正
    private String adjustedEndTime;

    // 調整分
    private Integer adjustMinutes;

    // 修正理由
    private String adjustReason;
}