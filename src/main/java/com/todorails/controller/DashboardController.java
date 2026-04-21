package com.todorails.controller;

import com.todorails.model.Task;
import com.todorails.model.User;
import com.todorails.service.TaskService;
import com.todorails.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class DashboardController {

    private final TaskService taskService;
    private final UserService userService;

    public DashboardController(TaskService taskService, UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal,
                            @RequestParam(defaultValue = "priority") String sort) {
        User user = userService.findByUsername(principal.getName());

        // Sort tasks based on selected option
        List<Task> tasks;
        if (sort.equals("date")) {
            tasks = taskService.getTasksSortedByDueDate(user);
        } else {
            tasks = taskService.getTasksForUser(user);
        }

        // Task Count Summary
        long totalTasks = tasks.size();
        long completedTasks = tasks.stream().filter(Task::isCompleted).count();
        long pendingTasks = totalTasks - completedTasks;

        LocalDate today = LocalDate.now();
        LocalDate threeDaysLater = today.plusDays(3);

        model.addAttribute("tasks", tasks);
        model.addAttribute("user", user);
        model.addAttribute("today", today);
        model.addAttribute("threeDaysLater", threeDaysLater);
        model.addAttribute("serverTime", LocalDateTime.now());
        model.addAttribute("newTask", new Task());
        model.addAttribute("sort", sort);
        model.addAttribute("totalTasks", totalTasks);
        model.addAttribute("completedTasks", completedTasks);
        model.addAttribute("pendingTasks", pendingTasks);

        return "dashboard";
    }

    @PostMapping("/tasks/add")
    public String addTask(@RequestParam String title,
                          @RequestParam String description,
                          @RequestParam Task.Priority priority,
                          @RequestParam Task.TaskType type,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                          Principal principal,
                          Model model) {

        // Backend date validation
        if (dueDate.isBefore(LocalDate.now())) {
            User user = userService.findByUsername(principal.getName());
            List<Task> tasks = taskService.getTasksForUser(user);
            long totalTasks = tasks.size();
            long completedTasks = tasks.stream().filter(Task::isCompleted).count();
            long pendingTasks = totalTasks - completedTasks;
            LocalDate today = LocalDate.now();

            model.addAttribute("tasks", tasks);
            model.addAttribute("user", user);
            model.addAttribute("today", today);
            model.addAttribute("threeDaysLater", today.plusDays(3));
            model.addAttribute("serverTime", LocalDateTime.now());
            model.addAttribute("newTask", new Task());
            model.addAttribute("sort", "priority");
            model.addAttribute("totalTasks", totalTasks);
            model.addAttribute("completedTasks", completedTasks);
            model.addAttribute("pendingTasks", pendingTasks);
            model.addAttribute("dateError", "⚠️ Due date cannot be in the past!");
            return "dashboard";
        }

        User user = userService.findByUsername(principal.getName());
        Task task = Task.builder()
                .title(title)
                .description(description)
                .priority(priority)
                .type(type)
                .dueDate(dueDate)
                .completed(false)
                .user(user)
                .build();
        taskService.saveTask(task);
        return "redirect:/dashboard";
    }

    @GetMapping("/tasks/edit/{id}")
    public String editTaskPage(@PathVariable Long id, Model model, Principal principal) {
        Task task = taskService.getTaskById(id);
        model.addAttribute("task", task);
        return "edit-task";
    }

    @PostMapping("/tasks/edit/{id}")
    public String editTask(@PathVariable Long id,
                           @RequestParam String title,
                           @RequestParam String description,
                           @RequestParam Task.Priority priority,
                           @RequestParam Task.TaskType type,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
                           Model model) {

        // Backend date validation for edit
        if (dueDate.isBefore(LocalDate.now())) {
            Task task = taskService.getTaskById(id);
            model.addAttribute("task", task);
            model.addAttribute("dateError", "⚠️ Due date cannot be in the past!");
            return "edit-task";
        }

        Task task = taskService.getTaskById(id);
        task.setTitle(title);
        task.setDescription(description);
        task.setPriority(priority);
        task.setType(type);
        task.setDueDate(dueDate);
        taskService.saveTask(task);
        return "redirect:/dashboard";
    }

    @PostMapping("/tasks/delete/{id}")
    public String deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return "redirect:/dashboard";
    }

    @PostMapping("/tasks/toggle/{id}")
    public String toggleTask(@PathVariable Long id) {
        taskService.toggleComplete(id);
        return "redirect:/dashboard";
    }
}