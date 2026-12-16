
package com.wellBeing.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.wellBeing.entity.Habit;
import com.wellBeing.entity.User;
import com.wellBeing.service.HabitService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/habits")
public class HabitController {

    @Autowired
    private HabitService habitService;

    // Get logged-in user
    private User getCurrentUser(HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {

            throw new RuntimeException("User not logged in!");
        }

        return user;
    }

    // Get all habits
    @GetMapping("/getHabit")
    public ResponseEntity<List<Habit>> getHabit(HttpSession session) {

        User user = getCurrentUser(session);

        return ResponseEntity.ok(habitService.getHabit(user));
    }

    // Add habit
    @PostMapping("/addHabit")
    public ResponseEntity<Habit> addHabit(
            @RequestBody Habit habit,
            HttpSession session) {

        User user = getCurrentUser(session);

        Habit savedHabit = habitService.addHabit(habit, user);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedHabit);
    }

    // Mark habit as completed
    @PutMapping("/{habitId}/mark")
    public ResponseEntity<Habit> markAsDone(
            @PathVariable Long habitId,
            HttpSession session) {

        User user = getCurrentUser(session);

        Habit habit = habitService.markHabitAsDone(habitId, user);

        return ResponseEntity.ok(habit);
    }

    // Get highest streak habit
    @GetMapping("/streak-summary")
    public ResponseEntity<Habit> getStreakSummary(HttpSession session) {

        User user = getCurrentUser(session);

        Habit habit = habitService.getTopStreakHabit(user);

        if (habit == null) {

            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(habit);
    }

    // Delete habit
    @DeleteMapping("/{habitId}")
    public ResponseEntity<Void> deleteHabit(
            @PathVariable Long habitId,
            HttpSession session) {

        User user = getCurrentUser(session);

        habitService.deleteHabit(habitId, user);

        return ResponseEntity.noContent().build();
    }
}
