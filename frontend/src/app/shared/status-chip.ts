import { Component, input } from '@angular/core';
import { StatusLabel } from './labels';

@Component({
  selector: 'app-status',
  template: '<span [class]="label().tone">{{ label().text }}</span>',
  styles: `
    span {
      display: inline-block; padding: .15rem .6rem; border-radius: 99px; white-space: nowrap;
      font-size: .8125rem; font-weight: 600; line-height: 1.4;
      background: var(--neutral-tint); color: #46524f;
    }
    .good { background: var(--good-tint); color: var(--good); }
    .warn { background: var(--warn-tint); color: var(--warn); }
    .bad { background: var(--bad-tint); color: var(--bad); }
    .info { background: var(--brand-tint); color: var(--brand-dark); }
  `,
})
export class StatusChip {
  readonly label = input.required<StatusLabel>();
}
