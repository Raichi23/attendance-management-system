package com.example.attendance.DTO;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClosingPeriod {
    private LocalDate startDate;
    private LocalDate endDate;

    public ClosingPeriod(LocalDate startDate, LocalDate endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }
}