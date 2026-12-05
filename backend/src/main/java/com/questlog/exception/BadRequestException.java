package com.questlog.exception;

/** A request that breaks a business rule, for example assigning a task to an admin. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
