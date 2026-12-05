package com.questlog.config;

import com.questlog.model.Role;
import com.questlog.model.User;
import com.questlog.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Creates demo accounts the first time the app starts on an empty database. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        userRepository.save(user("Admin", "admin@questlog.local", "admin123", Role.ADMIN));
        userRepository.save(user("Sara", "sara@questlog.local", "member123", Role.MEMBER));
        userRepository.save(user("Omar", "omar@questlog.local", "member123", Role.MEMBER));
    }

    private User user(String name, String email, String rawPassword, Role role) {
        return new User(name, email, passwordEncoder.encode(rawPassword), role);
    }
}
