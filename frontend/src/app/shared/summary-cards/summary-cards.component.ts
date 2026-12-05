import { Component, input } from '@angular/core';
import { TaskSummary } from '../../models/task';

@Component({
  selector: 'app-summary-cards',
  template: `
    <div class="cards">
      <div class="card total"><span class="count">{{ summary().total }}</span><span class="label">Total</span></div>
      <div class="card todo"><span class="count">{{ summary().todo }}</span><span class="label">To Do</span></div>
      <div class="card in-progress"><span class="count">{{ summary().inProgress }}</span><span class="label">In Progress</span></div>
      <div class="card done"><span class="count">{{ summary().done }}</span><span class="label">Done</span></div>
    </div>
  `,
  styles: `
    .cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 14px; margin-bottom: 20px; }
    .card { position: relative; overflow: hidden; background: var(--surface); border: 1px solid var(--border);
            border-radius: var(--radius); box-shadow: var(--shadow); padding: 16px 18px;
            display: flex; flex-direction: column; gap: 2px; }
    .card::before { content: ''; position: absolute; inset: 0 0 auto 0; height: 4px; background: #94a3b8; }
    .card.total { background: var(--brand-gradient); border-color: transparent; color: #fff; }
    .card.total::before { display: none; }
    .card.total .label { color: rgba(255, 255, 255, 0.85); }
    .card.in-progress::before { background: #0ea5e9; }
    .card.done::before { background: #10b981; }
    .count { font-size: 2rem; font-weight: 800; line-height: 1.1; }
    .label { font-size: 0.85rem; font-weight: 500; color: var(--muted); }
  `
})
export class SummaryCardsComponent {
  readonly summary = input.required<TaskSummary>();
}
