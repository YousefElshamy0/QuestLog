import { Component, computed, input } from '@angular/core';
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
    <div class="progress card-surface">
      <div class="progress-text">
        <span>Overall progress</span>
        <strong>{{ percentDone() }}% done</strong>
      </div>
      <div class="bar" role="progressbar" aria-label="Tasks done" [attr.aria-valuenow]="percentDone()"
           aria-valuemin="0" aria-valuemax="100">
        <div class="fill" [style.width.%]="percentDone()"></div>
      </div>
    </div>
  `,
  styles: `
    .cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 14px; margin-bottom: 14px; }
    .card { position: relative; overflow: hidden; background: var(--surface); border: 1px solid var(--border);
            border-radius: var(--radius); box-shadow: var(--shadow); padding: 16px 18px;
            display: flex; flex-direction: column; gap: 2px; animation: card-in 0.35s ease-out both; }
    .card:nth-child(2) { animation-delay: 0.05s; }
    .card:nth-child(3) { animation-delay: 0.1s; }
    .card:nth-child(4) { animation-delay: 0.15s; }
    .card::before { content: ''; position: absolute; inset: 0 0 auto 0; height: 4px; background: #94a3b8; }
    .card.total { background: var(--brand-gradient); border-color: transparent; color: #fff; }
    .card.total::before { display: none; }
    .card.total .label { color: rgba(255, 255, 255, 0.85); }
    .card.in-progress::before { background: #0ea5e9; }
    .card.done::before { background: #10b981; }
    .count { font-size: 2rem; font-weight: 800; line-height: 1.1; }
    .label { font-size: 0.85rem; font-weight: 500; color: var(--muted); }
    .progress { padding: 14px 18px; margin-bottom: 16px; }
    .progress-text { display: flex; justify-content: space-between; font-size: 0.85rem; color: var(--muted); margin-bottom: 8px; }
    .progress-text strong { color: var(--text); }
    .bar { height: 10px; border-radius: 999px; background: #e2e8f0; overflow: hidden; }
    .fill { height: 100%; border-radius: 999px; background: linear-gradient(90deg, #14b8a6, #10b981);
            transition: width 0.5s ease; }
    @keyframes card-in { from { opacity: 0; transform: translateY(8px); } }
  `
})
export class SummaryCardsComponent {
  readonly summary = input.required<TaskSummary>();

  readonly percentDone = computed(() => {
    const { total, done } = this.summary();
    return total === 0 ? 0 : Math.round((done / total) * 100);
  });
}
