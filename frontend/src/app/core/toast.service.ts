import { Injectable, signal } from '@angular/core';

export interface Toast {
  id: number;
  message: string;
  type: 'success' | 'error';
}

/** Short messages shown in the corner after an action, e.g. "Task deleted". */
@Injectable({ providedIn: 'root' })
export class ToastService {
  private nextId = 1;
  readonly toasts = signal<Toast[]>([]);

  success(message: string): void {
    this.show(message, 'success');
  }

  error(message: string): void {
    this.show(message, 'error');
  }

  dismiss(id: number): void {
    this.toasts.update(list => list.filter(toast => toast.id !== id));
  }

  private show(message: string, type: Toast['type']): void {
    const id = this.nextId++;
    // Keep at most 3 on screen.
    this.toasts.update(list => [...list, { id, message, type }].slice(-3));
    setTimeout(() => this.dismiss(id), 3000);
  }
}
