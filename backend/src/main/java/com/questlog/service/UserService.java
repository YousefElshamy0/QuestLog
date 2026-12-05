package com.questlog.service;

import com.questlog.dto.UserResponse;
import com.questlog.model.Role;
import com.questlog.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findMembers() {
        return userRepository.findByRoleOrderByNameAsc(Role.MEMBER).stream()
                .map(UserResponse::from)
                .toList();
    }
}
