package com.example.attendance.service;

import com.example.attendance.entity.WorkCalendar;
import com.example.attendance.repository.WorkCalendarRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Year;

/**
 * 勤務カレンダー自動生成サービス
 */
@Service
public class WorkCalendarService {

    private final WorkCalendarRepository workCalendarRepository;

    public WorkCalendarService(WorkCalendarRepository workCalendarRepository) {
        this.workCalendarRepository = workCalendarRepository;
    }

    /**
     * 指定年の1年分の勤務カレンダーを作成する
     *
     * 方針:
     * - 土曜日・日曜日は休日
     * - 平日は営業日
     * - 既に登録済みの日付はスキップ
     *
     * ※ 祝日は今後、手動登録または一括投入で対応可能
     */
    @Transactional
    public void generateYearCalendar(int year) {

        LocalDate current = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);

        while (!current.isAfter(end)) {

            // 既に登録済みなら何もしない
            if (!workCalendarRepository.existsByTargetDate(current)) {

                WorkCalendar calendar = new WorkCalendar();
                calendar.setTargetDate(current);

                // 曜日を見て土日判定
                DayOfWeek dayOfWeek = current.getDayOfWeek();

                if (dayOfWeek == DayOfWeek.SATURDAY) {
                    calendar.setWorkingDay(false);
                    calendar.setHolidayName("土曜日");

                } else if (dayOfWeek == DayOfWeek.SUNDAY) {
                    calendar.setWorkingDay(false);
                    calendar.setHolidayName("日曜日");

                } else {
                    calendar.setWorkingDay(true);
                    calendar.setHolidayName(null);
                }

                workCalendarRepository.save(calendar);
            }

            current = current.plusDays(1);
        }
    }

    /**
     * 前年・今年・翌年の勤務カレンダーを作成する
     *
     * 締日や月跨ぎに備えて3年分用意しておく
     */
    @Transactional
    public void generateDefaultCalendars() {
        int currentYear = Year.now().getValue();

        generateYearCalendar(currentYear - 1);
        generateYearCalendar(currentYear);
        generateYearCalendar(currentYear + 1);
    }
}