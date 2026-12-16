
package com.wellBeing.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TaskFocusSummaryDto {

    private Long taskId;

    private String taskName;

    private int totalFocusMinutes;

    private int totalSessions;
}
