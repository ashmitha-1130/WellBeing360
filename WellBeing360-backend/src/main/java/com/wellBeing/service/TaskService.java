
package com.wellBeing.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.wellBeing.entity.Task;
import com.wellBeing.entity.User;
import com.wellBeing.repository.TaskRepository;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    // Get all tasks belonging to a particular user
    public List<Task> getTasksForUser(User user) {

        return taskRepository.findByUser_UserId(user.getUserId());
    }

    // Add a new task
    public Task addTask(Task task, User user) {

        task.setUser(user);

        return taskRepository.save(task);
    }

    // Update an existing task
    public Task updateTaskForUser(Long id, Task updatedTask, User user) {

        Task existing = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!existing.getUser().getUserId().equals(user.getUserId())) {

            throw new RuntimeException("Unauthorized access");
        }

        existing.setTask(updatedTask.getTask());
        existing.setCompleted(updatedTask.isCompleted());

        return taskRepository.save(existing);
    }

    // Delete a task
    public void deleteTaskForUser(Long id, User user) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!task.getUser().getUserId().equals(user.getUserId())) {

            throw new RuntimeException("Unauthorized access");
        }

        taskRepository.delete(task);
    }
}
