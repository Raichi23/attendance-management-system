package com.example.attendance.repository;

import com.example.attendance.entity.WorkCalendar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkCalendarRepository extends JpaRepository<WorkCalendar, Long> {

    /**
     * 指定日を1件取得
     */
    Optional<WorkCalendar> findByTargetDate(LocalDate targetDate);

    /**
     * 指定期間の勤務カレンダーを取得
     */
    List<WorkCalendar> findByTargetDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * その日付が既に登録済みか確認
     */
    boolean existsByTargetDate(LocalDate targetDate);
}