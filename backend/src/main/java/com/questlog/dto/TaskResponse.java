package com.questlog.dto;

import com.questlog.model.Task;
import com.questlog.model.TaskStatus;

import java.time.Instant;
import java.time.LocalDate;

public record TaskResponse(
        Long id,
        String title,
        String description,
        LocalDate dueDate,
        TaskStatus status,
        Long assigneeId,
        String assigneeName,
        String createdByName,
        Instant createdAt,
        Instant updatedAt) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDueDate(),
                task.getStatus(),
                task.getAssignee().getId(),
                task.getAssignee().getName(),
                task.getCreatedBy().getName(),
                task.getCreatedAt(),
                task.getUpdatedAt());
    }
}
