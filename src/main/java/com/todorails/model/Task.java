package com.todorails.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    private TaskType type;

    private LocalDate dueDate;

    private boolean completed;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public enum Priority { HIGH, MEDIUM, LOW }
    public enum TaskType { PERSONAL, OFFICIAL }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public TaskType getType() { return type; }
    public void setType(TaskType type) { this.type = type; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String title, description;
        private Priority priority;
        private TaskType type;
        private LocalDate dueDate;
        private boolean completed;
        private User user;

        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder priority(Priority priority) { this.priority = priority; return this; }
        public Builder type(TaskType type) { this.type = type; return this; }
        public Builder dueDate(LocalDate dueDate) { this.dueDate = dueDate; return this; }
        public Builder completed(boolean completed) { this.completed = completed; return this; }
        public Builder user(User user) { this.user = user; return this; }

        public Task build() {
            Task t = new Task();
            t.title = this.title;
            t.description = this.description;
            t.priority = this.priority;
            t.type = this.type;
            t.dueDate = this.dueDate;
            t.completed = this.completed;
            t.user = this.user;
            return t;
        }
    }
}