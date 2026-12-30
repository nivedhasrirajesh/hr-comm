import { DatePipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';
import { MatIcon } from '@angular/material/icon';
import { Resignation } from '../../core/models';

type StepState = 'done' | 'current' | 'rejected' | 'waiting' | 'skipped';
interface Step { title: string; state: StepState; text: string; at?: string; comments?: string | null; }

const ICONS: Record<StepState, string> = {
  done: 'check', current: 'hourglass_empty', rejected: 'close', waiting: '', skipped: 'remove',
};

/** Works out the four steps: Submitted, Manager review, HR review and Final status. */
export function buildSteps(resignation: Resignation): Step[] {
  const { status, history } = resignation;
  const review = (stage: 'MANAGER' | 'HR', title: string): Step => {
    const entry = history.find((item) => item.stage === stage);
    if (entry) {
      const approved = entry.decision === 'APPROVED';
      return {
        title, state: approved ? 'done' : 'rejected', at: entry.decidedAt, comments: entry.comments,
        text: `${approved ? 'Approved' : 'Rejected'} by ${entry.approverName}`,
      };
    }
    if (status === `PENDING_${stage}`) {
      const reviewer = stage === 'MANAGER' ? resignation.managerName ?? 'the manager' : 'the HR team';
      return { title, state: 'current', text: `Waiting for ${reviewer}` };
    }
    if (stage === 'MANAGER') {
      return { title, state: 'skipped', text: 'Not needed' };
    }
    return status === 'REJECTED'
      ? { title, state: 'skipped', text: 'Not needed' }
      : { title, state: 'waiting', text: 'Starts after the manager review' };
  };

  const final: Step = { title: 'Final status', state: 'waiting', text: 'No decision yet' };
  if (status === 'APPROVED') {
    Object.assign(final, { state: 'done', text: 'Resignation approved' });
  } else if (status === 'REJECTED') {
    Object.assign(final, { state: 'rejected', text: 'Resignation rejected' });
  }
  return [
    { title: 'Submitted', state: 'done', at: resignation.submittedAt, text: `By ${resignation.employeeName}` },
    review('MANAGER', 'Manager review'),
    review('HR', 'HR review'),
    final,
  ];
}

@Component({
  selector: 'app-approval-timeline',
  imports: [DatePipe, MatIcon],
  template: `
    <ol>
      @for (step of steps(); track step.title) {
        <li [class]="step.state">
          <span class="marker" aria-hidden="true">@if (icons[step.state]) {<mat-icon>{{ icons[step.state] }}</mat-icon>}</span>
          <div class="wrap">
            <h3>{{ step.title }}</h3>
            <p class="muted small">{{ step.text }}@if (step.at) {, {{ step.at | date: 'd MMM y, HH:mm' }}}</p>
            @if (step.comments) { <p class="comment prose">{{ step.comments }}</p> }
          </div>
        </li>
      }
    </ol>
  `,
  styles: `
    li { position: relative; display: flex; gap: .9rem; padding-bottom: 1.4rem; }
    li:last-child { padding-bottom: 0; }
    li:not(:last-child)::before { content: ''; position: absolute; left: 14px; top: 30px; bottom: 0; width: 2px; background: var(--line); }
    li.done:not(:last-child)::before { background: var(--brand); }
    .marker {
      display: grid; place-items: center; flex-shrink: 0; width: 30px; height: 30px; border-radius: 50%;
      border: 2px solid var(--line); background: var(--surface); color: var(--ink-soft);
    }
    mat-icon { width: 18px; height: 18px; font-size: 18px; }
    .done .marker { background: var(--brand); border-color: var(--brand); color: #fff; }
    .current .marker { background: var(--accent); border-color: var(--accent); color: var(--ink); }
    .rejected .marker { background: var(--bad); border-color: var(--bad); color: #fff; }
    .waiting h3, .skipped h3 { color: var(--ink-soft); }
    .comment { margin-top: .4rem; padding: .55rem .8rem; border-radius: 8px; background: var(--page); font-size: .9375rem; }
  `,
})
export class ApprovalTimeline {
  readonly resignation = input.required<Resignation>();
  protected readonly icons = ICONS;
  protected readonly steps = computed(() => buildSteps(this.resignation()));
}
