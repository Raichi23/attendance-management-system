package com.example.attendance.DTO;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AttendanceRow {

    private LocalDate date;
    private String weekday;

    private String status;

    private String workScheduleName;
    private LocalTime scheduledStart;
    private LocalTime scheduledEnd;

    private LocalTime checkIn;
    private LocalTime breakStart;
    private LocalTime breakEnd;
    private LocalTime outingStart;
    private LocalTime outingEnd;
    private LocalTime checkOut;

    private String workTime;
    private String lateTime;
    private String earlyLeaveTime;
    private String overtimeTime;

    private String nightWorkTime;
    private String holidayWorkTime;
    private String holidayNightWorkTime;

    // 休日判定・休日名
    private boolean holiday;
    private String holidayName;

    private Long attendanceId;

    private LocalTime adjustedCheckIn;
    private LocalTime adjustedCheckOut;
    private String adjustReason;
}