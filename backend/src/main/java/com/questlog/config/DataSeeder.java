package com.questlog.config;

import com.questlog.model.Role;
import com.questlog.model.Task;
import com.questlog.model.TaskStatus;
import com.questlog.model.User;
import com.questlog.repository.TaskRepository;
import com.questlog.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/** Creates demo accounts and sample tasks the first time the app starts on an empty database. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, TaskRepository taskRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        // Team leader is the admin; the rest of the team are members.
        User yousef = userRepository.save(user("Yousef Khaled", "yousef@questlog.local", "admin123", Role.ADMIN));
        User amar = userRepository.save(user("Amar Sayed", "amar@questlog.local", "member123", Role.MEMBER));
        User mohamed = userRepository.save(user("Mohamed Wael", "mohamed@questlog.local", "member123", Role.MEMBER));
        User ahmed = userRepository.save(user("Ahmed Asar", "ahmed@questlog.local", "member123", Role.MEMBER));
        User omar = userRepository.save(user("Omar Helal", "omar@questlog.local", "member123", Role.MEMBER));

        LocalDate today = LocalDate.now();
        task("Write the SRS document", "Functional and non-functional requirements", today.plusDays(3), amar, yousef, TaskStatus.IN_PROGRESS);
        task("Draw the ERD", "users, tasks and task_status_history tables", today.plusDays(5), mohamed, yousef, TaskStatus.TODO);
        task("Set up the GitHub repository", "Branches, README and .gitignore", today.minusDays(2), omar, yousef, TaskStatus.DONE);
        task("Prepare the use-case diagram", null, today.minusDays(1), ahmed, yousef, TaskStatus.TODO);
        task("Write service unit tests", "JUnit + Mockito for TaskService", today.plusDays(7), omar, yousef, TaskStatus.IN_PROGRESS);
        task("Rehearse the final demo", null, today.plusDays(14), amar, yousef, TaskStatus.TODO);
    }

    private User user(String name, String email, String rawPassword, Role role) {
        return new User(name, email, passwordEncoder.encode(rawPassword), role);
    }

    private void task(String title, String description, LocalDate dueDate,
                      User assignee, User createdBy, TaskStatus status) {
        Task task = new Task(title, description, dueDate, assignee, createdBy);
        task.setStatus(status);
        taskRepository.save(task);
    }
}
