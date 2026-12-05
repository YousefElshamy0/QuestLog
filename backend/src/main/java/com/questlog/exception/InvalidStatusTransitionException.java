package com.questlog.exception;

import com.questlog.model.TaskStatus;

public class InvalidStatusTransitionException extends BadRequestException {

    public InvalidStatusTransitionException(TaskStatus from, TaskStatus to) {
        super("Cannot move a task from " + from + " to " + to);
    }
}
