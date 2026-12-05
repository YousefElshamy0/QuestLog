package com.questlog.dto;

import com.questlog.model.Role;
import com.questlog.model.User;
import com.questlog.security.CurrentUser;

public record UserResponse(Long id, String name, String email, Role role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    public static UserResponse from(CurrentUser user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
