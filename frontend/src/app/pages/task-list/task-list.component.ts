import { DatePipe } from '@angular/common';
import { Component, HostListener, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Subscription, finalize } from 'rxjs';
import { AuthService } from '../../core/auth.service';
import { TaskService } from '../../core/task.service';
import { UserService } from '../../core/user.service';
import { HistoryEntry, STATUSES, STATUS_LABELS, Task, TaskStatus, TaskSummary, isOverdue } from '../../models/task';
import { User } from '../../models/user';
import { StatusBadgeComponent } from '../../shared/status-badge/status-badge.component';
import { SummaryCardsComponent } from '../../shared/summary-cards/summary-cards.component';

interface StatusAction {
  label: string;
  target: TaskStatus;
}

@Component({
  selector: 'app-task-list',
  imports: [DatePipe, FormsModule, RouterLink, StatusBadgeComponent, SummaryCardsComponent],
  templateUrl: './task-list.component.html',
  styleUrl: './task-list.component.css'
})
export class TaskListComponent implements OnInit {
  private readonly taskService = inject(TaskService);
  private readonly userService = inject(UserService);
  readonly auth = inject(AuthService);

  readonly statuses = STATUSES;
  readonly statusLabels = STATUS_LABELS;
  readonly isOverdue = isOverdue;

  readonly tasks = signal<Task[]>([]);
  readonly summary = signal<TaskSummary>({ total: 0, todo: 0, inProgress: 0, done: 0 });
  readonly members = signal<User[]>([]);
  readonly error = signal<string | null>(null);
  readonly loading = signal(false);

  /** Id of the task whose actions dropdown is open. */
  readonly openMenuId = signal<number | null>(null);
  readonly menuOpensUp = signal(false);
  /** Id of the task with a request in flight, so its actions can't be clicked twice. */
  readonly busyTaskId = signal<number | null>(null);

  readonly historyTask = signal<Task | null>(null);
  readonly history = signal<HistoryEntry[]>([]);
  readonly historyLoading = signal(false);

  private listRequest?: Subscription;

  statusFilter: TaskStatus | null = null;
  assigneeFilter: number | null = null;

  ngOnInit(): void {
    if (this.auth.isAdmin()) {
      this.userService.getMembers().subscribe({
        next: members => this.members.set(members),
        error: () => this.error.set('Could not load team members')
      });
    }
    this.refresh();
  }

  refresh(): void {
    // Drop the previous request so a slow, older response can't overwrite a newer filter.
    this.listRequest?.unsubscribe();
    this.loading.set(true);
    this.listRequest = this.taskService
      .getTasks(this.statusFilter, this.assigneeFilter)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: tasks => this.tasks.set(tasks),
        error: () => this.error.set('Could not load tasks')
      });
    this.taskService.getSummary().subscribe({
      next: summary => this.summary.set(summary),
      error: () => this.error.set('Could not load the summary')
    });
  }

  clearFilters(): void {
    this.statusFilter = null;
    this.assigneeFilter = null;
    this.refresh();
  }

  actionsFor(task: Task): StatusAction[] {
    switch (task.status) {
      case 'TODO':
        return [{ label: 'Start', target: 'IN_PROGRESS' }];
      case 'IN_PROGRESS':
        return [
          { label: 'Mark Done', target: 'DONE' },
          { label: 'Back to To Do', target: 'TODO' }
        ];
      case 'DONE':
        return [{ label: 'Reopen', target: 'IN_PROGRESS' }];
    }
  }

  toggleMenu(taskId: number, event: Event): void {
    event.stopPropagation();
    // Open upwards when the menu would not fit below the button.
    const button = event.currentTarget as HTMLElement | null;
    const spaceBelow = button ? window.innerHeight - button.getBoundingClientRect().bottom : Infinity;
    this.menuOpensUp.set(spaceBelow < 240);
    this.openMenuId.update(open => (open === taskId ? null : taskId));
  }

  @HostListener('document:click')
  closeMenu(): void {
    this.openMenuId.set(null);
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    this.closeMenu();
    this.closeHistory();
  }

  changeStatus(task: Task, target: TaskStatus): void {
    this.closeMenu();
    this.error.set(null);
    this.busyTaskId.set(task.id);
    this.taskService
      .changeStatus(task.id, target)
      .pipe(finalize(() => this.busyTaskId.set(null)))
      .subscribe({
        next: () => this.refresh(),
        error: err => this.error.set(err.error?.message ?? 'Could not change status')
      });
  }

  delete(task: Task): void {
    this.closeMenu();
    if (!confirm(`Delete "${task.title}"? This cannot be undone.`)) {
      return;
    }
    this.error.set(null);
    this.busyTaskId.set(task.id);
    this.taskService
      .delete(task.id)
      .pipe(finalize(() => this.busyTaskId.set(null)))
      .subscribe({
        next: () => this.refresh(),
        error: err => this.error.set(err.error?.message ?? 'Could not delete task')
      });
  }

  showHistory(task: Task): void {
    this.closeMenu();
    this.historyTask.set(task);
    this.history.set([]);
    this.historyLoading.set(true);
    this.taskService
      .getHistory(task.id)
      .pipe(finalize(() => this.historyLoading.set(false)))
      .subscribe({
        next: entries => this.history.set(entries),
        error: () => this.error.set('Could not load history')
      });
  }

  closeHistory(): void {
    this.historyTask.set(null);
  }
}
