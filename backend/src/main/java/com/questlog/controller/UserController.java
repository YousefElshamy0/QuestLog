package com.questlog.controller;

import com.questlog.dto.UserResponse;
import com.questlog.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/members")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> members() {
        return userService.findMembers();
    }
}
