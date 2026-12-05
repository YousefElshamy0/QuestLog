import { Component, input } from '@angular/core';
import { TaskSummary } from '../../models/task';

@Component({
  selector: 'app-summary-cards',
  template: `
    <div class="cards">
      <div class="card"><span class="count">{{ summary().total }}</span><span>Total</span></div>
      <div class="card todo"><span class="count">{{ summary().todo }}</span><span>To Do</span></div>
      <div class="card in-progress"><span class="count">{{ summary().inProgress }}</span><span>In Progress</span></div>
      <div class="card done"><span class="count">{{ summary().done }}</span><span>Done</span></div>
    </div>
  `,
  styles: `
    .cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(140px, 1fr)); gap: 12px; margin-bottom: 20px; }
    .card { background: #fff; border: 1px solid #e5e7eb; border-left: 4px solid #6b7280; border-radius: 8px;
            padding: 12px 16px; display: flex; flex-direction: column; }
    .card.todo { border-left-color: #9ca3af; }
    .card.in-progress { border-left-color: #2563eb; }
    .card.done { border-left-color: #16a34a; }
    .count { font-size: 1.8rem; font-weight: 700; }
  `
})
export class SummaryCardsComponent {
  readonly summary = input.required<TaskSummary>();
}
