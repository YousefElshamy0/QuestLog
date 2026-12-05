import { Component, input } from '@angular/core';

/** The QuestLog logo: a quest scroll with an exclamation mark, like a quest marker in games. */
@Component({
  selector: 'app-quest-icon',
  template: `
    <svg [attr.width]="size()" [attr.height]="size()" viewBox="0 0 64 64" role="img" aria-label="QuestLog logo">
      <!-- scroll paper -->
      <rect x="14" y="12" width="36" height="40" rx="3" fill="#FEF3C7" stroke="#B45309" stroke-width="2.5" />
      <!-- rolled ends -->
      <rect x="9" y="7" width="46" height="10" rx="5" fill="#FBBF24" stroke="#B45309" stroke-width="2.5" />
      <rect x="9" y="47" width="46" height="10" rx="5" fill="#FBBF24" stroke="#B45309" stroke-width="2.5" />
      <circle cx="14" cy="12" r="2" fill="#B45309" />
      <circle cx="50" cy="52" r="2" fill="#B45309" />
      <!-- quest marker "!" -->
      <rect x="28.5" y="20" width="7" height="16" rx="3.5" fill="#C2410C" />
      <circle cx="32" cy="41.5" r="3.6" fill="#C2410C" />
    </svg>
  `,
  styles: `
    :host { display: inline-flex; }
    svg { display: block; filter: drop-shadow(0 2px 3px rgba(15, 23, 42, 0.25)); }
  `
})
export class QuestIconComponent {
  readonly size = input(32);
}
