package com.wellBeing.entity;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DateWisePomodoroDto {

    private LocalDate date;
    private int totalFocusMinutes;
    private int totalSessions;
}