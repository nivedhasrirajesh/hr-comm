import { Component, input } from '@angular/core';
import { MatIcon } from '@angular/material/icon';
import { RouterLink } from '@angular/router';

/** A number with a label that links to the matching page. */
@Component({
  selector: 'app-summary-card',
  imports: [MatIcon, RouterLink],
  template: `
    <a class="card" [routerLink]="link()">
      <span class="label">{{ label() }} <mat-icon aria-hidden="true">{{ icon() }}</mat-icon></span>
      <strong>{{ value() }}</strong>
      <span class="note">{{ note() }}</span>
    </a>
  `,
  styles: `
    :host { display: block; height: 100%; }
    a {
      display: grid; align-content: start; gap: .15rem; height: 100%; color: inherit; text-decoration: none;
      transition: border-color .15s, box-shadow .15s;
      &:hover { border-color: var(--brand); box-shadow: 0 4px 16px rgb(15 91 87 / .08); }
    }
    .label { display: flex; justify-content: space-between; font-weight: 600; }
    mat-icon { color: var(--brand); }
    strong { font-size: 2rem; line-height: 1.2; font-weight: 700; letter-spacing: -.02em; }
    .note { color: var(--ink-soft); font-size: .875rem; overflow-wrap: anywhere; }
  `,
})
export class SummaryCard {
  readonly label = input.required<string>();
  readonly icon = input.required<string>();
  readonly value = input.required<number>();
  readonly note = input('');
  readonly link = input.required<string>();
}
