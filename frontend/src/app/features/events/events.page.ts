import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { MatButton } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatDialog } from '@angular/material/dialog';
import { MatIcon } from '@angular/material/icon';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { createLoader } from '../../core/loader';
import { CompanyEvent } from '../../core/models';
import { ToastService } from '../../core/toast.service';
import { ConfirmService } from '../../shared/confirm.dialog';
import { DateBlock } from '../../shared/date-block';
import { ItemActions } from '../../shared/item-actions';
import { EVENT_STATUS } from '../../shared/labels';
import { PageHeader } from '../../shared/page-header';
import { StateView } from '../../shared/state-view';
import { StatusChip } from '../../shared/status-chip';
import { EventDialog } from './event.dialog';

@Component({
  imports: [
    DateBlock, ItemActions, MatButton, MatButtonToggleModule, MatIcon, PageHeader, StateView, StatusChip,
  ],
  template: `
    <app-page-header heading="Events" text="Company events you can join.">
      @if (isHr()) {
        <button matButton="filled" type="button" (click)="edit()"><mat-icon>add</mat-icon>Add event</button>
      }
    </app-page-header>

    @if (isHr()) {
      <mat-button-toggle-group class="mb-3" hideSingleSelectionIndicator [value]="show()" (change)="show.set($event.value)" aria-label="Filter events">
        <mat-button-toggle value="current">Upcoming</mat-button-toggle>
        <mat-button-toggle value="finished">Finished</mat-button-toggle>
      </mat-button-toggle-group>
    }

    <app-state [loading]="loader.loading()" [hasData]="!!loader.data()" [error]="loader.error()" (retry)="loader.reload()"
               [empty]="events().length === 0" emptyIcon="event_busy"
               [emptyText]="show() === 'current' ? 'No events are planned right now.' : 'There are no finished events.'">
      <ul class="stack">
        @for (event of events(); track event.id) {
          <li class="card">
            <app-date-block [date]="event.startAt" />
            <article class="wrap">
              <div class="title">
                <h2>{{ event.title }}</h2>
                <app-status [label]="status[event.status]" />
              </div>
              <p class="facts muted small">
                <span><mat-icon aria-hidden="true">schedule</mat-icon>{{ timeRange(event) }}</span>
                <span><mat-icon aria-hidden="true">place</mat-icon>{{ event.venue }}</span>
              </p>
              <p class="prose">{{ event.description }}</p>
            </article>
            @if (isHr()) {
              <app-item-actions [name]="event.title" (edit)="edit(event)" (remove)="remove(event)" />
            }
          </li>
        }
      </ul>
    </app-state>
  `,
  styles: `
    li { display: flex; align-items: flex-start; gap: 1.25rem; }
    article { flex: 1; }
    .title { display: flex; flex-wrap: wrap; align-items: center; gap: .35rem .75rem; }
    .facts { display: flex; flex-wrap: wrap; gap: .25rem 1.25rem; margin: .4rem 0 .6rem; }
    .facts span { display: inline-flex; align-items: center; gap: .35rem; }
    .facts mat-icon { width: 18px; height: 18px; font-size: 18px; }
    @media (max-width: 575px) {
      li { flex-wrap: wrap; gap: 1rem; }
      article { flex-basis: calc(100% - 72px); }
      app-item-actions { margin-left: auto; }
    }
  `,
  providers: [DatePipe],
})
export class EventsPage {
  private readonly api = inject(ApiService);
  private readonly dialog = inject(MatDialog);
  private readonly confirm = inject(ConfirmService);
  private readonly toast = inject(ToastService);
  private readonly datePipe = inject(DatePipe);

  protected readonly isHr = inject(AuthService).isHr;
  protected readonly status = EVENT_STATUS;
  protected readonly loader = createLoader(() => this.api.events.list());
  protected readonly show = signal<'current' | 'finished'>('current');
  protected readonly events = computed(() => {
    const all = this.loader.data() ?? [];
    return this.show() === 'finished'
      ? all.filter((event) => event.status === 'COMPLETED')
      : all.filter((event) => event.status !== 'COMPLETED').sort((a, b) => a.startAt.localeCompare(b.startAt));
  });

  /** "10:00 to 12:00", or with dates when the event lasts longer than a day. */
  protected timeRange(event: CompanyEvent): string {
    const sameDay = event.startAt.slice(0, 10) === event.endAt.slice(0, 10);
    const format = sameDay ? 'HH:mm' : 'd MMM y, HH:mm';
    return `${this.datePipe.transform(event.startAt, format)} to ${this.datePipe.transform(event.endAt, format)}`;
  }

  protected edit(event?: CompanyEvent): void {
    this.dialog.open(EventDialog, { data: event, width: '600px' }).afterClosed().subscribe((saved) => {
      if (saved) {
        this.toast.success(event ? 'Event updated' : 'Event added and employees notified');
        this.loader.reload();
      }
    });
  }

  protected remove(event: CompanyEvent): void {
    this.confirm.delete('event', event.title, () => this.api.events.delete(event.id)).subscribe(() => {
      this.toast.success('Event deleted');
      this.loader.reload();
    });
  }
}
