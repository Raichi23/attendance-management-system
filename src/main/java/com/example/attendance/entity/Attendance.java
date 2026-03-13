package com.example.attendance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.LocalDate;

@Entity
@Table(name = "attendance", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "work_date"})
})
@Getter
@Setter
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "work_date")
    private LocalDate workDate;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    // ★追加：休憩
    private LocalDateTime breakStart;
    private LocalDateTime breakEnd;

    // ★追加：外出
    private LocalDateTime outingStart;
    private LocalDateTime outingEnd;

    // システムが計算した勤務分（保存用）
    private Integer systemMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private AttendanceStatus status;

    // ユーザーが調整する分
    private Integer adjustMinutes;

    // getter / setter（手書きが残ってるので、既存スタイル維持）
    public Long getId() { return id; }
    public String getUserId() { return userId; }
    public LocalDate getWorkDate() { return workDate; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public Integer getSystemMinutes() { return systemMinutes; }
    public Integer getAdjustMinutes() { return adjustMinutes; }
    public AttendanceStatus getStatus() { return status; }

    // ★追加 getter
    public LocalDateTime getBreakStart() { return breakStart; }
    public LocalDateTime getBreakEnd() { return breakEnd; }
    public LocalDateTime getOutingStart() { return outingStart; }
    public LocalDateTime getOutingEnd() { return outingEnd; }

    public void setId(Long id) { this.id = id; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public void setSystemMinutes(Integer systemMinutes) { this.systemMinutes = systemMinutes; }
    public void setAdjustMinutes(Integer adjustMinutes) { this.adjustMinutes = adjustMinutes; }
    public void setStatus(AttendanceStatus status) { this.status = status; }

    // ★追加 setter
    public void setBreakStart(LocalDateTime breakStart) { this.breakStart = breakStart; }
    public void setBreakEnd(LocalDateTime breakEnd) { this.breakEnd = breakEnd; }
    public void setOutingStart(LocalDateTime outingStart) { this.outingStart = outingStart; }
    public void setOutingEnd(LocalDateTime outingEnd) { this.outingEnd = outingEnd; }

    // 管理者または本人が修正した出勤時刻
    private LocalDateTime adjustedStartTime;

    // 管理者または本人が修正した退勤時刻
    private LocalDateTime adjustedEndTime;

    // 修正理由
    private String adjustReason;

    @PrePersist
    public void prePersist() {
        if (this.workDate == null && this.startTime != null) {
            this.workDate = startTime.toLocalDate();
        }
    }
}