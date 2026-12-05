package com.questlog.service;

import com.questlog.dto.TaskRequest;
import com.questlog.dto.TaskResponse;
import com.questlog.exception.BadRequestException;
import com.questlog.exception.InvalidStatusTransitionException;
import com.questlog.model.Role;
import com.questlog.model.Task;
import com.questlog.model.TaskStatus;
import com.questlog.model.TaskStatusHistory;
import com.questlog.model.User;
import com.questlog.repository.TaskRepository;
import com.questlog.repository.TaskStatusHistoryRepository;
import com.questlog.repository.UserRepository;
import com.questlog.security.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskStatusHistoryRepository historyRepository;

    @InjectMocks
    private TaskService taskService;

    private User admin;
    private User sara;
    private User omar;
    private CurrentUser adminActor;
    private CurrentUser omarActor;

    @BeforeEach
    void setUp() {
        admin = user(1L, "Admin", Role.ADMIN);
        sara = user(2L, "Sara", Role.MEMBER);
        omar = user(3L, "Omar", Role.MEMBER);
        adminActor = CurrentUser.from(admin);
        omarActor = CurrentUser.from(omar);
    }

    @Test
    void createTask_withValidData_savesTaskWithTodoStatus() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(sara));
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse result = taskService.createTask(
                new TaskRequest("  Draw the ERD  ", "Three tables", LocalDate.now().plusDays(2), 2L), adminActor);

        assertThat(result.title()).isEqualTo("Draw the ERD");
        assertThat(result.status()).isEqualTo(TaskStatus.TODO);
        assertThat(result.assigneeName()).isEqualTo("Sara");
        assertThat(result.createdByName()).isEqualTo("Admin");
    }

    @Test
    void createTask_withBlankTitle_isRejected() {
        TaskRequest request = new TaskRequest("   ", null, LocalDate.now(), 2L);

        assertThatThrownBy(() -> taskService.createTask(request, adminActor))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Title");
        verify(taskRepository, never()).save(any());
    }

    @Test
    void createTask_withUnknownAssignee_isRejected() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        TaskRequest request = new TaskRequest("Task", null, LocalDate.now(), 99L);

        assertThatThrownBy(() -> taskService.createTask(request, adminActor))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("does not exist");
        verify(taskRepository, never()).save(any());
    }

    @Test
    void createTask_assignedToAdmin_isRejected() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        TaskRequest request = new TaskRequest("Task", null, LocalDate.now(), 1L);

        assertThatThrownBy(() -> taskService.createTask(request, adminActor))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("team members");
    }

    @Test
    void findTask_ofAnotherMember_isDenied() {
        Task sarasTask = task(10L, sara, TaskStatus.TODO);
        when(taskRepository.findById(10L)).thenReturn(Optional.of(sarasTask));

        assertThatThrownBy(() -> taskService.findTask(10L, omarActor))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void changeStatus_validTransition_savesTaskAndHistoryRecord() {
        Task task = task(10L, omar, TaskStatus.TODO);
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(userRepository.findById(3L)).thenReturn(Optional.of(omar));
        when(taskRepository.save(task)).thenReturn(task);

        TaskResponse result = taskService.changeStatus(10L, TaskStatus.IN_PROGRESS, omarActor);

        assertThat(result.status()).isEqualTo(TaskStatus.IN_PROGRESS);
        ArgumentCaptor<TaskStatusHistory> history = ArgumentCaptor.forClass(TaskStatusHistory.class);
        verify(historyRepository).save(history.capture());
        assertThat(history.getValue().getOldStatus()).isEqualTo(TaskStatus.TODO);
        assertThat(history.getValue().getNewStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(history.getValue().getChangedBy()).isEqualTo(omar);
    }

    @Test
    void changeStatus_skippingAStep_isRejected() {
        Task task = task(10L, omar, TaskStatus.TODO);
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));

        assertThatThrownBy(() -> taskService.changeStatus(10L, TaskStatus.DONE, omarActor))
                .isInstanceOf(InvalidStatusTransitionException.class);
        assertThat(task.getStatus()).isEqualTo(TaskStatus.TODO);
        verify(historyRepository, never()).save(any());
    }

    @Test
    void changeStatus_toSameStatus_isRejected() {
        Task task = task(10L, omar, TaskStatus.IN_PROGRESS);
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));

        assertThatThrownBy(() -> taskService.changeStatus(10L, TaskStatus.IN_PROGRESS, omarActor))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void changeStatus_onAnotherMembersTask_isDenied() {
        Task sarasTask = task(10L, sara, TaskStatus.TODO);
        when(taskRepository.findById(10L)).thenReturn(Optional.of(sarasTask));

        assertThatThrownBy(() -> taskService.changeStatus(10L, TaskStatus.IN_PROGRESS, omarActor))
                .isInstanceOf(AccessDeniedException.class);
        verify(historyRepository, never()).save(any());
    }

    @Test
    void deleteTask_removesHistoryBeforeTask() {
        Task task = task(10L, sara, TaskStatus.DONE);
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));

        taskService.deleteTask(10L);

        InOrder order = inOrder(historyRepository, taskRepository);
        order.verify(historyRepository).deleteByTaskId(10L);
        order.verify(taskRepository).deleteById(10L);
    }

    // --- helpers -----------------------------------------------------------

    private static User user(Long id, String name, Role role) {
        User user = new User(name, name.toLowerCase() + "@questlog.local", "hash", role);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private Task task(Long id, User assignee, TaskStatus status) {
        Task task = new Task("Some task", null, LocalDate.now(), assignee, admin);
        ReflectionTestUtils.setField(task, "id", id);
        task.setStatus(status);
        return task;
    }
}
