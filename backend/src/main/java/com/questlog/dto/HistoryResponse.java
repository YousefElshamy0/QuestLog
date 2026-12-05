package com.questlog.dto;

import com.questlog.model.TaskStatus;
import com.questlog.model.TaskStatusHistory;

import java.time.Instant;

public record HistoryResponse(
        Long id,
        TaskStatus oldStatus,
        TaskStatus newStatus,
        String changedByName,
        Instant changedAt) {

    public static HistoryResponse from(TaskStatusHistory history) {
        return new HistoryResponse(
                history.getId(),
                history.getOldStatus(),
                history.getNewStatus(),
                history.getChangedBy().getName(),
                history.getChangedAt());
    }
}
