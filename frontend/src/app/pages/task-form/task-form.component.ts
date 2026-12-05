import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TaskService } from '../../core/task.service';
import { ToastService } from '../../core/toast.service';
import { UserService } from '../../core/user.service';
import { TaskRequest } from '../../models/task';
import { User } from '../../models/user';

@Component({
  selector: 'app-task-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './task-form.component.html',
  styleUrl: './task-form.component.css'
})
export class TaskFormComponent implements OnInit {
  private readonly taskService = inject(TaskService);
  private readonly userService = inject(UserService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  readonly form = inject(FormBuilder).group({
    title: ['', [Validators.required, Validators.maxLength(100), Validators.pattern(/\S/)]],
    description: ['', Validators.maxLength(1000)],
    dueDate: ['', Validators.required],
    assigneeId: [null as number | null, Validators.required]
  });

  readonly members = signal<User[]>([]);
  readonly error = signal<string | null>(null);
  readonly saving = signal(false);
  readonly loading = signal(false);
  taskId: number | null = null;

  ngOnInit(): void {
    this.userService.getMembers().subscribe({
      next: members => this.members.set(members),
      error: () => this.error.set('Could not load team members')
    });

    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.taskId = Number(id);
      this.loading.set(true);
      this.taskService.getTask(this.taskId).subscribe({
        next: task => {
          this.form.setValue({
            title: task.title,
            description: task.description ?? '',
            dueDate: task.dueDate,
            assigneeId: task.assigneeId
          });
          this.loading.set(false);
        },
        error: err => {
          this.error.set(err.error?.message ?? 'Could not load the task');
          this.loading.set(false);
        }
      });
    }
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    const request: TaskRequest = {
      title: value.title!,
      description: value.description || null,
      dueDate: value.dueDate!,
      assigneeId: value.assigneeId!
    };

    this.saving.set(true);
    this.error.set(null);
    const save$ = this.taskId
      ? this.taskService.update(this.taskId, request)
      : this.taskService.create(request);

    save$.subscribe({
      next: () => {
        this.toast.success(this.taskId ? 'Task updated' : 'Task created');
        this.router.navigate(['/tasks']);
      },
      error: err => {
        this.error.set(err.error?.message ?? 'Could not save the task');
        this.saving.set(false);
      }
    });
  }

  hasError(field: 'title' | 'description' | 'dueDate' | 'assigneeId'): boolean {
    const control = this.form.controls[field];
    return control.touched && control.invalid;
  }
}
