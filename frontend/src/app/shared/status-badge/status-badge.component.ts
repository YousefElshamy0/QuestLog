import { Component, computed, input } from '@angular/core';
import { STATUS_LABELS, TaskStatus } from '../../models/task';

@Component({
  selector: 'app-status-badge',
  template: `<span class="badge" [class]="cssClass()">{{ label() }}</span>`,
  styles: `
    .badge { display: inline-block; padding: 2px 10px; border-radius: 999px; font-size: 0.8rem; font-weight: 600; }
    .todo { background: #e5e7eb; color: #374151; }
    .in-progress { background: #dbeafe; color: #1d4ed8; }
    .done { background: #dcfce7; color: #15803d; }
  `
})
export class StatusBadgeComponent {
  readonly status = input.required<TaskStatus>();

  readonly label = computed(() => STATUS_LABELS[this.status()]);
  readonly cssClass = computed(() => 'badge ' + this.status().toLowerCase().replace('_', '-'));
}
