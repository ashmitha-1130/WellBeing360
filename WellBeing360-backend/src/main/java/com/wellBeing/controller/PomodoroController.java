
package com.wellBeing.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.wellBeing.entity.DateWisePomodoroDto;
import com.wellBeing.entity.PomodoroSession;
import com.wellBeing.entity.PomodoroSummaryDto;
import com.wellBeing.entity.TaskFocusSummaryDto;
import com.wellBeing.entity.User;
import com.wellBeing.service.PomodoroService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/pomodoro")
public class PomodoroController {

    @Autowired
    private PomodoroService pomodoroService;

    // Get current logged-in user
    private User getCurrentUser(HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            throw new RuntimeException("User not logged in");
        }

        return user;
    }

    // Complete and save a Pomodoro session
    @PostMapping("/complete")
    public ResponseEntity<?> completeSession(
            @RequestParam(required = false) Long taskId,
            @RequestParam PomodoroSession.SessionType sessionType,
            @RequestParam Integer durationMinutes,
            HttpSession session) {

        User user = getCurrentUser(session);

        PomodoroSession saved = pomodoroService.completeSession(
                user, taskId, sessionType, durationMinutes);

        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // Get all Pomodoro sessions
    @GetMapping("/getSessions")
    public ResponseEntity<?> getSessions(HttpSession session) {

        User user = getCurrentUser(session);

        List<PomodoroSession> sessions =
                pomodoroService.getSessions(user);

        if (sessions.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(sessions);
    }

    // Get only focus sessions
    @GetMapping("/focusSessions")
    public ResponseEntity<?> getFocusSessions(HttpSession session) {

        User user = getCurrentUser(session);

        List<PomodoroSession> sessions =
                pomodoroService.getFocusSessions(user);

        if (sessions.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(sessions);
    }

    // Get daily focus summary
    @GetMapping("/daily-summary")
    public ResponseEntity<?> getDailySummary(HttpSession session) {

        User user = getCurrentUser(session);

        PomodoroSummaryDto summary =
                pomodoroService.getDailySummary(user);

        return ResponseEntity.ok(summary);
    }

    // Get weekly focus summary
    @GetMapping("/weekly-summary")
    public ResponseEntity<?> getWeeklySummary(HttpSession session) {

        User user = getCurrentUser(session);

        PomodoroSummaryDto summary =
                pomodoroService.getWeeklySummary(user);

        return ResponseEntity.ok(summary);
    }
    

    // Get task-wise focus summary
    @GetMapping("/task-summary")
    public ResponseEntity<?> getTaskFocusSummary(HttpSession session) {

        User user = getCurrentUser(session);

        List<TaskFocusSummaryDto> summary =
                pomodoroService.getTaskFocusSummary(user);

        return ResponseEntity.ok(summary);
    }
    
    @GetMapping("/date-wise-summary")
    public ResponseEntity<?> getDateWiseSummary(HttpSession session) {

        User user = getCurrentUser(session);

        List<DateWisePomodoroDto> summary =
            pomodoroService.getDateWiseSummary(user);

        return ResponseEntity.ok(summary);
    }


}
