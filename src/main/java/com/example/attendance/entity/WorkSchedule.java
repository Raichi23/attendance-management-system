package com.example.attendance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Entity
@Table(name = "work_schedule")
@Getter
@Setter
public class WorkSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 例: 通常勤務 / 遅番 / バイト
    @Column(nullable = false)
    private String name;

    // 所定出勤時刻
    @Column(nullable = false)
    private LocalTime startTime;

    // 所定退勤時刻
    @Column(nullable = false)
    private LocalTime endTime;

    // 所定休憩時間（分）
    @Column(nullable = false)
    private Integer breakMinutes;
}