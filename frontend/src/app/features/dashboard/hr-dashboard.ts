import { DatePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { MatIcon } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { createLoader } from '../../core/loader';
import { ActivityItem, ResignationStatus } from '../../core/models';
import { RESIGNATION_STATUS } from '../../shared/labels';
import { StateView } from '../../shared/state-view';
import { MyNotesCard } from './my-notes-card';
import { SummaryCard } from './summary-card';

const ACTIVITY_ICONS: Record<ActivityItem['type'], string> = {
  EVENT: 'event', ANNOUNCEMENT: 'campaign', RESIGNATION: 'assignment',
};
const STATUS_ORDER: ResignationStatus[] = ['PENDING_MANAGER', 'PENDING_HR', 'APPROVED', 'REJECTED'];

@Component({
  selector: 'app-hr-dashboard',
  imports: [DatePipe, MatIcon, MyNotesCard, RouterLink, StateView, SummaryCard],
  template: `
    <app-state [loading]="loader.loading()" [hasData]="!!loader.data()" [error]="loader.error()" (retry)="loader.reload()">
      @if (loader.data(); as data) {
        <div class="row g-3 mb-3">
          <div class="col-12 col-sm-6 col-xl-3">
            <app-summary-card label="Employees" icon="groups" link="/admin/employees" [value]="data.employeeCount" note="Active accounts" />
          </div>
          <div class="col-12 col-sm-6 col-xl-3">
            <app-summary-card label="Events" icon="event" link="/events" [value]="data.upcomingEventCount" note="Upcoming or happening now" />
          </div>
          <div class="col-12 col-sm-6 col-xl-3">
            <app-summary-card label="Pending resignations" icon="assignment" link="/resignation" [value]="data.pendingResignationCount"
                              [note]="data.resignationSummary.PENDING_HR + ' waiting for HR'" />
          </div>
          <div class="col-12 col-sm-6 col-xl-3">
            <app-summary-card label="Announcements" icon="campaign" link="/announcements" [value]="data.activeAnnouncementCount" note="Active now" />
          </div>
        </div>
        <div class="row g-3">
          <div class="col-12 col-lg-7">
            <section class="card h">
              <div class="card-head"><h2>Recent activity</h2></div>
              <ul class="rows">
                @for (item of data.recentActivity; track $index) {
                  <li>
                    <a [routerLink]="item.link">
                      <mat-icon aria-hidden="true">{{ icons[item.type] }}</mat-icon>
                      <span class="wrap">{{ item.text }}</span>
                      <time class="muted small" [attr.datetime]="item.at">{{ item.at | date: 'd MMM' }}</time>
                    </a>
                  </li>
                } @empty {
                  <li class="muted">Nothing has happened yet.</li>
                }
              </ul>
            </section>
          </div>
          <div class="col-12 col-lg-5 stack">
            <section class="card">
              <div class="card-head">
                <h2>Resignation summary</h2>
                <a class="plain-link small" routerLink="/resignation">All requests</a>
              </div>
              <dl>
                @for (bar of bars(); track bar.label) {
                  <div>
                    <dt>{{ bar.label }}</dt>
                    <dd>{{ bar.count }}</dd>
                    <span class="track" aria-hidden="true"><span [style.width.%]="bar.percent"></span></span>
                  </div>
                }
              </dl>
            </section>
            <app-my-notes-card />
          </div>
        </div>
      }
    </app-state>
  `,
  styles: `
    .h { height: 100%; }
    li a { display: flex; align-items: center; gap: .85rem; color: inherit; text-decoration: none; }
    li a:hover .wrap { text-decoration: underline; text-underline-offset: 3px; }
    li .wrap { flex: 1; }
    li mat-icon { color: var(--brand); }
    time { white-space: nowrap; }
    dl { display: grid; gap: 1.1rem; }
    dl > div { display: grid; grid-template-columns: 1fr auto; gap: .35rem; }
    dd { font-weight: 650; font-variant-numeric: tabular-nums; }
    .track { grid-column: 1 / -1; height: 8px; border-radius: 4px; background: var(--neutral-tint); }
    .track span { display: block; height: 100%; border-radius: 4px; background: var(--brand); }
  `,
})
export class HrDashboardView {
  private readonly api = inject(ApiService);
  protected readonly loader = createLoader(() => this.api.hrDashboard());
  protected readonly icons = ACTIVITY_ICONS;
  protected readonly bars = computed(() => {
    const summary = this.loader.data()?.resignationSummary;
    if (!summary) return [];
    const total = STATUS_ORDER.reduce((sum, status) => sum + summary[status], 0);
    return STATUS_ORDER.map((status) => ({
      label: RESIGNATION_STATUS[status].text,
      count: summary[status],
      percent: total ? (summary[status] / total) * 100 : 0,
    }));
  });
}
