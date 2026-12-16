
package com.wellBeing.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PomodoroSummaryDto {

    private int totalFocusMinutes;

    private int totalSessions;

    private double totalFocusHours;
}
