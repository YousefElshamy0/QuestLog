import { Component, computed, input } from '@angular/core';
import { STATUS_LABELS, TaskStatus } from '../../models/task';

@Component({
  selector: 'app-status-badge',
  template: `<span class="badge" [class]="cssClass()">{{ label() }}</span>`,
  styles: `
    .badge { display: inline-flex; align-items: center; gap: 6px; padding: 3px 10px; border-radius: 999px;
             font-size: 0.78rem; font-weight: 600; line-height: 1.4; white-space: nowrap; }
    .badge::before { content: ''; width: 6px; height: 6px; border-radius: 50%; background: currentColor; }
    .todo { background: #f1f5f9; color: #475569; }
    .in-progress { background: #e0f2fe; color: #0369a1; }
    .done { background: #d1fae5; color: #047857; }
  `
})
export class StatusBadgeComponent {
  readonly status = input.required<TaskStatus>();

  readonly label = computed(() => STATUS_LABELS[this.status()]);
  readonly cssClass = computed(() => 'badge ' + this.status().toLowerCase().replace('_', '-'));
}
