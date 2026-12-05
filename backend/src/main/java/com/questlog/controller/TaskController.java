package com.questlog.controller;

import com.questlog.dto.HistoryResponse;
import com.questlog.dto.StatusUpdateRequest;
import com.questlog.dto.SummaryResponse;
import com.questlog.dto.TaskRequest;
import com.questlog.dto.TaskResponse;
import com.questlog.model.TaskStatus;
import com.questlog.security.CurrentUser;
import com.questlog.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Every endpoint needs a logged-in ADMIN or MEMBER. Admin-only endpoints add a stricter
 * method-level rule, which replaces this class-level one.
 */
@RestController
@RequestMapping("/api/tasks")
@PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskResponse> list(@AuthenticationPrincipal CurrentUser user,
                                   @RequestParam(required = false) TaskStatus status,
                                   @RequestParam(required = false) Long assigneeId) {
        return taskService.findTasks(user, status, assigneeId);
    }

    @GetMapping("/summary")
    public SummaryResponse summary(@AuthenticationPrincipal CurrentUser user) {
        return taskService.getSummary(user);
    }

    @GetMapping("/{id}")
    public TaskResponse get(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user) {
        return taskService.findTask(id, user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public TaskResponse create(@Valid @RequestBody TaskRequest request, @AuthenticationPrincipal CurrentUser user) {
        return taskService.createTask(request, user);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public TaskResponse update(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return taskService.updateTask(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        taskService.deleteTask(id);
    }

    /** Admins can change any task; members only their own (checked in the service). */
    @PatchMapping("/{id}/status")
    public TaskResponse changeStatus(@PathVariable Long id,
                                     @Valid @RequestBody StatusUpdateRequest request,
                                     @AuthenticationPrincipal CurrentUser user) {
        return taskService.changeStatus(id, request.status(), user);
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasRole('ADMIN')")
    public List<HistoryResponse> history(@PathVariable Long id) {
        return taskService.getHistory(id);
    }
}
