package com.questlog.service;

import com.questlog.dto.HistoryResponse;
import com.questlog.dto.SummaryResponse;
import com.questlog.dto.TaskRequest;
import com.questlog.dto.TaskResponse;
import com.questlog.exception.BadRequestException;
import com.questlog.exception.InvalidStatusTransitionException;
import com.questlog.exception.NotFoundException;
import com.questlog.model.Task;
import com.questlog.model.TaskStatus;
import com.questlog.model.TaskStatusHistory;
import com.questlog.model.User;
import com.questlog.repository.TaskRepository;
import com.questlog.repository.TaskStatusHistoryRepository;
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
    private final TaskStatusHistoryRepository historyRepository;

    public TaskService(TaskRepository taskRepository,
                       UserRepository userRepository,
                       TaskStatusHistoryRepository historyRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.historyRepository = historyRepository;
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
        Task task = getTask(taskId);
        historyRepository.deleteByTaskId(taskId);
        taskRepository.delete(task);
    }

    /**
     * Changes the status and records it in the history table.
     * Both writes happen in one transaction, so they succeed or fail together.
     */
    @Transactional
    public TaskResponse changeStatus(Long taskId, TaskStatus newStatus, CurrentUser actor) {
        Task task = getTask(taskId);
        checkCanAccess(task, actor);

        TaskStatus oldStatus = task.getStatus();
        if (!oldStatus.canMoveTo(newStatus)) {
            throw new InvalidStatusTransitionException(oldStatus, newStatus);
        }

        task.setStatus(newStatus);
        User changedBy = userRepository.findById(actor.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));
        historyRepository.save(new TaskStatusHistory(task, changedBy, oldStatus, newStatus));
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<HistoryResponse> getHistory(Long taskId) {
        getTask(taskId);
        return historyRepository.findByTaskId(taskId).stream()
                .map(HistoryResponse::from)
                .toList();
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
