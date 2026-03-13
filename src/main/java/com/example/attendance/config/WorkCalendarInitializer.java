package com.example.attendance.config;

import com.example.attendance.service.WorkCalendarService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * アプリ起動時に勤務カレンダーを自動生成する
 */
@Component
public class WorkCalendarInitializer implements CommandLineRunner {

    private final WorkCalendarService workCalendarService;

    public WorkCalendarInitializer(WorkCalendarService workCalendarService) {
        this.workCalendarService = workCalendarService;
    }

    @Override
    public void run(String... args) {
        // 起動時に前年・今年・翌年を用意
        workCalendarService.generateDefaultCalendars();
    }
}