
package com.wellBeing.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.wellBeing.entity.Task;
import com.wellBeing.entity.User;
import com.wellBeing.service.TaskService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    // Get logged-in user from session
    private User getUserSession(HttpSession session) {

        User user = (User) session.getAttribute("user");

        if (user == null) {
            throw new RuntimeException("User not logged in!");
        }

        return user;
    }

    // Get all tasks of logged-in user
    @GetMapping
    public List<Task> getTasks(HttpSession session) {

        User user = getUserSession(session);

        return taskService.getTasksForUser(user);
    }

    // Add a new task
    @PostMapping
    public Task addTask(@RequestBody Task task, HttpSession session) {

        User user = getUserSession(session);

        return taskService.addTask(task, user);
    }

    // Update an existing task
    @PutMapping("/{id}")
    public Task updateTask(
            @PathVariable Long id,
            @RequestBody Task updatedTask,
            HttpSession session) {

        User user = getUserSession(session);

        return taskService.updateTaskForUser(id, updatedTask, user);
    }

    // Delete a task
    @DeleteMapping("/{id}")
    public void deleteTask(
            @PathVariable Long id,
            HttpSession session) {

        User user = getUserSession(session);

        taskService.deleteTaskForUser(id, user);
    }
}
