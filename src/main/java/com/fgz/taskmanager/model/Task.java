package com.fgz.taskmanager.model;

import java.time.LocalDate;
import java.util.UUID;

public class Task {
    private String id;
    private String name;
    private String description;
    private TaskPriority priority;
    private TaskUrgency urgency;
    private LocalDate deadline;
    private boolean completed;

    public Task() {
        this.id = UUID.randomUUID().toString();
        this.priority = TaskPriority.MEDIUM;
        this.urgency = TaskUrgency.NORMAL;
        this.completed = false;
    }

    public Task(String name, String description, TaskPriority priority, TaskUrgency urgency, LocalDate deadline) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.description = description;
        this.priority = priority != null ? priority : TaskPriority.MEDIUM;
        this.urgency = urgency != null ? urgency : TaskUrgency.NORMAL;
        this.deadline = deadline;
        this.completed = false;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public TaskUrgency getUrgency() {
        return urgency;
    }

    public void setUrgency(TaskUrgency urgency) {
        this.urgency = urgency;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean isOverdue() {
        if (deadline == null) {
            return false;
        }
        return LocalDate.now().isAfter(deadline);
    }

    public boolean isNearDeadline() {
        if (deadline == null) {
            return false;
        }
        return LocalDate.now().plusDays(1).isAfter(deadline) && !isOverdue();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return id.equals(task.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}