import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';

/** A small calendar page with month, day and weekday. */
@Component({
  selector: 'app-date-block',
  imports: [DatePipe],
  template: `
    <time [attr.datetime]="date()">
      <span class="month">{{ date() | date: 'MMM' }}</span>
      <span class="day">{{ date() | date: 'd' }}</span>
      <span class="weekday">{{ date() | date: 'EEE' }}</span>
    </time>
  `,
  styles: `
    :host { flex-shrink: 0; }
    time {
      display: grid; width: 56px; text-align: center; overflow: hidden;
      border: 1px solid var(--line); border-radius: 10px; background: var(--surface); line-height: 1.2;
    }
    .month { background: var(--brand); color: #fff; font-size: .75rem; font-weight: 650; padding: .15rem 0; }
    .day { font-size: 1.375rem; font-weight: 700; padding-top: .2rem; font-variant-numeric: tabular-nums; }
    .weekday { font-size: .75rem; color: var(--ink-soft); padding-bottom: .25rem; }
  `,
})
export class DateBlock {
  readonly date = input.required<string>();
}
