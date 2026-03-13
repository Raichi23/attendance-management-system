package com.example.attendance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 勤務カレンダー
 * 1日ごとに、その日が営業日か休日かを保持する
 */
@Entity
@Table(name = "work_calendar")
@Getter
@Setter
public class WorkCalendar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 対象日
     * 1日1レコードにしたいので unique を付ける
     */
    @Column(nullable = false, unique = true)
    private LocalDate targetDate;

    /**
     * true  = 営業日
     * false = 休日
     */
    @Column(nullable = false)
    private boolean workingDay;

    /**
     * 休日名
     * 例: 土曜日 / 日曜日 / 建国記念の日 / 会社休日
     * 営業日の場合は null でもOK
     */
    private String holidayName;
}