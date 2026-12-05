package com.questlog.model;

public enum TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE;

    /**
     * A task moves one step at a time: forward (TODO -> IN_PROGRESS -> DONE)
     * or one step back to correct a mistake.
     */
    public boolean canMoveTo(TaskStatus next) {
        return Math.abs(next.ordinal() - this.ordinal()) == 1;
    }
}
