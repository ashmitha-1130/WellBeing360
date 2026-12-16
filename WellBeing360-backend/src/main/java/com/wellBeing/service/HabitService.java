
package com.wellBeing.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.wellBeing.entity.Habit;
import com.wellBeing.entity.User;
import com.wellBeing.repository.HabitRepository;

@Service
public class HabitService {

    @Autowired
    private HabitRepository habitRepository;

    // Get all habits of a user
    public List<Habit> getHabit(User user) {

        return habitRepository.findByUser(user);
    }

    // Add a new habit
    public Habit addHabit(Habit habit, User user) {

        habit.setUser(user);

        return habitRepository.save(habit);
    }

    // Mark habit as completed
    public Habit markHabitAsDone(Long habitId, User user) {

        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new RuntimeException("Habit not found"));

        if (!habit.getUser().getUserId().equals(user.getUserId())) {

            throw new RuntimeException("Unauthorized");
        }

        LocalDate today = LocalDate.now();

        boolean shouldIncrement = false;

        if (habit.getFrequency() == Habit.Frequency.Daily) {

            if (habit.getLastCompletedDate() == null ||
                    !habit.getLastCompletedDate().isEqual(today)) {

                shouldIncrement = true;
            }

        } else if (habit.getFrequency() == Habit.Frequency.Weekly) {

            LocalDate last = habit.getLastCompletedDate();

            if (last == null || !last.plusWeeks(1).isAfter(today)) {

                shouldIncrement = true;
            }
        }

        if (shouldIncrement) {

            habit.setStreakCount(habit.getStreakCount() + 1);

            habit.setLastCompletedDate(today);
        }

        return habitRepository.save(habit);
    }

    // Get habit with highest streak
    public Habit getTopStreakHabit(User user) {

        List<Habit> habits = habitRepository.findByUser(user);

        return habits.stream()
                .max((h1, h2) -> Integer.compare(
                        h1.getStreakCount(),
                        h2.getStreakCount()))
                .orElse(null);
    }

    // Delete habit
    public void deleteHabit(Long habitId, User user) {

        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new RuntimeException("Habit not found"));

        if (!habit.getUser().getUserId().equals(user.getUserId())) {

            throw new RuntimeException("Unauthorized");
        }

        habitRepository.delete(habit);
    }
}
