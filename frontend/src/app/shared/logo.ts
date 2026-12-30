import { Component, booleanAttribute, input } from '@angular/core';

@Component({
  selector: 'app-logo',
  template: `
    <svg viewBox="0 0 32 32" width="32" height="32" aria-hidden="true">
      <path fill="var(--logo-back, var(--brand))"
            d="M6 3h20a4 4 0 0 1 4 4v14a4 4 0 0 1-4 4H15l-7 5v-5H6a4 4 0 0 1-4-4V7a4 4 0 0 1 4-4z" />
      <path fill="none" stroke="var(--logo-front, #fff)" stroke-width="3" stroke-linecap="round"
            d="M10 9v10M22 9v10M10 14h12" />
    </svg>
    <span [class.visually-hidden]="compact()">HR Communication</span>
  `,
  styles: `
    :host { display: inline-flex; align-items: center; gap: .65rem; font-weight: 700; letter-spacing: -.01em; font-size: 1.0625rem; }
    svg { flex-shrink: 0; }
  `,
})
export class Logo {
  readonly compact = input(false, { transform: booleanAttribute });
}
