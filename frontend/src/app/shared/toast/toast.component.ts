import { Component, inject } from '@angular/core';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-toasts',
  template: `
    <div class="toasts" aria-live="polite">
      @for (toast of toastService.toasts(); track toast.id) {
        <div class="toast" [class.error]="toast.type === 'error'" role="status">
          <span class="icon" aria-hidden="true">{{ toast.type === 'error' ? '!' : '✓' }}</span>
          <span>{{ toast.message }}</span>
          <button class="dismiss" aria-label="Dismiss" (click)="toastService.dismiss(toast.id)">✕</button>
        </div>
      }
    </div>
  `,
  styles: `
    .toasts { position: fixed; right: 20px; bottom: 20px; z-index: 100; display: flex; flex-direction: column; gap: 10px; }
    .toast { display: flex; align-items: center; gap: 10px; min-width: 240px; max-width: 360px; padding: 12px 14px;
             background: var(--text); color: #fff; border-radius: 10px; font-size: 0.9rem;
             box-shadow: 0 10px 30px rgba(15, 23, 42, 0.25); animation: toast-in 0.2s ease-out; }
    .icon { width: 22px; height: 22px; flex: none; display: grid; place-items: center; border-radius: 50%;
            background: var(--brand-gradient); font-size: 0.75rem; font-weight: 700; }
    .toast.error .icon { background: var(--danger); }
    .dismiss { margin-left: auto; padding: 2px 6px; border: none; background: transparent; color: #94a3b8; }
    .dismiss:hover:not(:disabled) { background: transparent; color: #fff; }
    @keyframes toast-in { from { opacity: 0; transform: translateY(10px); } }
  `
})
export class ToastComponent {
  readonly toastService = inject(ToastService);
}
