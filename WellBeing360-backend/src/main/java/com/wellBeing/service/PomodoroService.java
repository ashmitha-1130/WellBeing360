
package com.wellBeing.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.wellBeing.entity.DateWisePomodoroDto;
import com.wellBeing.entity.PomodoroSession;
import com.wellBeing.entity.PomodoroSummaryDto;
import com.wellBeing.entity.Task;
import com.wellBeing.entity.TaskFocusSummaryDto;
import com.wellBeing.entity.User;
import com.wellBeing.repository.PomodoroRepository;
import com.wellBeing.repository.TaskRepository;

@Service
public class PomodoroService {

    @Autowired
    private PomodoroRepository pomodoroRepo;

    @Autowired
    private TaskRepository taskRepo;

    // Save a completed Pomodoro session
    public PomodoroSession completeSession(
            User user,
            Long taskId,
            PomodoroSession.SessionType sessionType,
            Integer durationMinutes) {

        if (sessionType == null) {
            throw new IllegalArgumentException("Session type is required");
        }

        if (durationMinutes == null ||
                durationMinutes < 1 || durationMinutes > 180) {
            throw new IllegalArgumentException(
                    "Duration must be between 1 and 180 minutes");
        }

        Task task = null;

        // Focus sessions must be linked to a task
        if (sessionType == PomodoroSession.SessionType.FOCUS
                && taskId == null) {
            throw new IllegalArgumentException(
                    "A task is required for a focus session");
        }

        // Check task ownership if a task ID is provided
        if (taskId != null) {
            task = taskRepo.findById(taskId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Task not found"));

            if (!task.getUser().getUserId()
                    .equals(user.getUserId())) {
                throw new IllegalArgumentException(
                        "You cannot use another user's task");
            }
        }

        PomodoroSession session = new PomodoroSession();

        session.setUser(user);
        session.setTask(task);
        session.setSessionType(sessionType);
        session.setDurationMinutes(durationMinutes);
        session.setCompletedAt(LocalDateTime.now());

        return pomodoroRepo.save(session);
    }

    // Get all sessions of a user
    public List<PomodoroSession> getSessions(User user) {
        return pomodoroRepo.findByUser(user);
    }

    // Get only focus sessions of a user
    public List<PomodoroSession> getFocusSessions(User user) {
        return pomodoroRepo.findByUserAndSessionType(
                user,
                PomodoroSession.SessionType.FOCUS);
    }
    

    // Get daily focus summary
    public PomodoroSummaryDto getDailySummary(User user) {

        LocalDate today = LocalDate.now();

        LocalDateTime startDate = today.atStartOfDay();
        LocalDateTime endDate = today.atTime(LocalTime.MAX);

        List<PomodoroSession> sessions =
                pomodoroRepo.findByUserAndSessionTypeAndCompletedAtBetween(
                        user,
                        PomodoroSession.SessionType.FOCUS,
                        startDate,
                        endDate
                );

        int totalMinutes = sessions.stream()
                .mapToInt(PomodoroSession::getDurationMinutes)
                .sum();

        int totalSessions = sessions.size();

        double totalHours = totalMinutes / 60.0;

        return new PomodoroSummaryDto(
                totalMinutes,
                totalSessions,
                Math.round(totalHours * 100.0) / 100.0
        );
    }

    // Get weekly focus summary
    public PomodoroSummaryDto getWeeklySummary(User user) {

        LocalDate today = LocalDate.now();

        LocalDateTime startDate =
                today.minusDays(6).atStartOfDay();

        LocalDateTime endDate =
                today.atTime(LocalTime.MAX);

        List<PomodoroSession> sessions =
                pomodoroRepo.findByUserAndSessionTypeAndCompletedAtBetween(
                        user,
                        PomodoroSession.SessionType.FOCUS,
                        startDate,
                        endDate
                );

        int totalMinutes = sessions.stream()
                .mapToInt(PomodoroSession::getDurationMinutes)
                .sum();

        int totalSessions = sessions.size();

        double totalHours = totalMinutes / 60.0;

        return new PomodoroSummaryDto(
                totalMinutes,
                totalSessions,
                Math.round(totalHours * 100.0) / 100.0
        );
    }
    

    // Get task-wise focus summary
    public List<TaskFocusSummaryDto> getTaskFocusSummary(User user) {

        List<PomodoroSession> sessions =
                pomodoroRepo.findByUserAndSessionTypeAndTaskIsNotNull(
                        user,
                        PomodoroSession.SessionType.FOCUS
                );

        Map<Task, List<PomodoroSession>> groupedSessions =
                sessions.stream()
                        .collect(Collectors.groupingBy(
                                PomodoroSession::getTask
                        ));

        return groupedSessions.entrySet()
                .stream()
                .map(entry -> {

                    Task task = entry.getKey();

                    List<PomodoroSession> taskSessions =
                            entry.getValue();

                    int totalMinutes = taskSessions.stream()
                            .mapToInt(PomodoroSession::getDurationMinutes)
                            .sum();

                    int totalSessions = taskSessions.size();

                    return new TaskFocusSummaryDto(
                            task.getId(),
                            task.getTask(),
                            totalMinutes,
                            totalSessions
                    );
                })
                .toList();
    }
    
    public List<DateWisePomodoroDto> getDateWiseSummary(User user) {

        LocalDate today = LocalDate.now();

        LocalDateTime startDate = today.minusDays(6).atStartOfDay();
        LocalDateTime endDate = today.atTime(LocalTime.MAX);

        List<PomodoroSession> sessions =
            pomodoroRepo.findByUserAndSessionTypeAndCompletedAtBetween(
                user,
                PomodoroSession.SessionType.FOCUS,
                startDate,
                endDate
            );

        Map<LocalDate, List<PomodoroSession>> groupedSessions =
            sessions.stream().collect(
                Collectors.groupingBy(
                    session -> session.getCompletedAt().toLocalDate()
                )
            );

        return groupedSessions.entrySet().stream()
            .map(entry -> {

                LocalDate date = entry.getKey();

                List<PomodoroSession> dailySessions = entry.getValue();

                int totalMinutes = dailySessions.stream()
                    .mapToInt(PomodoroSession::getDurationMinutes)
                    .sum();

                int totalSessions = dailySessions.size();

                return new DateWisePomodoroDto(
                    date,
                    totalMinutes,
                    totalSessions
                );
            })
            .sorted((a, b) -> a.getDate().compareTo(b.getDate()))
            .toList();
    }


}
