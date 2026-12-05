import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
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

  readonly historyTask = signal<Task | null>(null);
  readonly history = signal<HistoryEntry[]>([]);

  statusFilter: TaskStatus | null = null;
  assigneeFilter: number | null = null;

  ngOnInit(): void {
    if (this.auth.isAdmin()) {
      this.userService.getMembers().subscribe(members => this.members.set(members));
    }
    this.refresh();
  }

  refresh(): void {
    this.taskService.getTasks(this.statusFilter, this.assigneeFilter).subscribe({
      next: tasks => this.tasks.set(tasks),
      error: () => this.error.set('Could not load tasks')
    });
    this.taskService.getSummary().subscribe(summary => this.summary.set(summary));
  }

  actionsFor(task: Task): StatusAction[] {
    switch (task.status) {
      case 'TODO':
        return [{ label: 'Start', target: 'IN_PROGRESS' }];
      case 'IN_PROGRESS':
        return [
          { label: 'Back to To Do', target: 'TODO' },
          { label: 'Mark Done', target: 'DONE' }
        ];
      case 'DONE':
        return [{ label: 'Reopen', target: 'IN_PROGRESS' }];
    }
  }

  changeStatus(task: Task, target: TaskStatus): void {
    this.error.set(null);
    this.taskService.changeStatus(task.id, target).subscribe({
      next: () => this.refresh(),
      error: err => this.error.set(err.error?.message ?? 'Could not change status')
    });
  }

  delete(task: Task): void {
    if (!confirm(`Delete "${task.title}"? This cannot be undone.`)) {
      return;
    }
    this.taskService.delete(task.id).subscribe({
      next: () => this.refresh(),
      error: () => this.error.set('Could not delete task')
    });
  }

  showHistory(task: Task): void {
    this.historyTask.set(task);
    this.history.set([]);
    this.taskService.getHistory(task.id).subscribe(entries => this.history.set(entries));
  }

  closeHistory(): void {
    this.historyTask.set(null);
  }
}
