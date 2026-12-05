package com.questlog.service;

import com.questlog.dto.SummaryResponse;
import com.questlog.dto.TaskRequest;
import com.questlog.dto.TaskResponse;
import com.questlog.exception.BadRequestException;
import com.questlog.exception.NotFoundException;
import com.questlog.model.Task;
import com.questlog.model.TaskStatus;
import com.questlog.model.User;
import com.questlog.repository.TaskRepository;
import com.questlog.repository.UserRepository;
import com.questlog.security.CurrentUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    /** Admins see every task (optionally filtered by assignee); members only see their own. */
    @Transactional(readOnly = true)
    public List<TaskResponse> findTasks(CurrentUser actor, TaskStatus status, Long assigneeId) {
        Long assigneeFilter = actor.isAdmin() ? assigneeId : actor.getId();
        return taskRepository.search(status, assigneeFilter).stream()
                .map(TaskResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse findTask(Long taskId, CurrentUser actor) {
        Task task = getTask(taskId);
        checkCanAccess(task, actor);
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse createTask(TaskRequest request, CurrentUser actor) {
        String title = requireTitle(request.title());
        User assignee = findMember(request.assigneeId());
        User creator = userRepository.findById(actor.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        Task task = new Task(title, request.description(), request.dueDate(), assignee, creator);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateTask(Long taskId, TaskRequest request) {
        Task task = getTask(taskId);
        String title = requireTitle(request.title());
        User assignee = findMember(request.assigneeId());

        task.updateDetails(title, request.description(), request.dueDate(), assignee);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long taskId) {
        taskRepository.delete(getTask(taskId));
    }

    @Transactional(readOnly = true)
    public SummaryResponse getSummary(CurrentUser actor) {
        if (actor.isAdmin()) {
            return SummaryResponse.of(
                    taskRepository.countByStatus(TaskStatus.TODO),
                    taskRepository.countByStatus(TaskStatus.IN_PROGRESS),
                    taskRepository.countByStatus(TaskStatus.DONE));
        }
        Long memberId = actor.getId();
        return SummaryResponse.of(
                taskRepository.countByAssigneeIdAndStatus(memberId, TaskStatus.TODO),
                taskRepository.countByAssigneeIdAndStatus(memberId, TaskStatus.IN_PROGRESS),
                taskRepository.countByAssigneeIdAndStatus(memberId, TaskStatus.DONE));
    }

    private Task getTask(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Task " + taskId + " not found"));
    }

    private User findMember(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("Assignee " + userId + " does not exist"));
        if (!user.isMember()) {
            throw new BadRequestException("Tasks can only be assigned to team members");
        }
        return user;
    }

    private void checkCanAccess(Task task, CurrentUser actor) {
        if (!actor.isAdmin() && !task.isAssignedTo(actor.getId())) {
            throw new AccessDeniedException("You can only access your own tasks");
        }
    }

    // The DTO is validated in the controller too; this keeps the rule true for any caller.
    private static String requireTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new BadRequestException("Title is required");
        }
        return title.trim();
    }
}
