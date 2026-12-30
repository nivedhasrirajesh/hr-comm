import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { MatButton } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatDialog } from '@angular/material/dialog';
import { MatIcon } from '@angular/material/icon';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { createLoader } from '../../core/loader';
import { Announcement } from '../../core/models';
import { ToastService } from '../../core/toast.service';
import { ConfirmService } from '../../shared/confirm.dialog';
import { ItemActions } from '../../shared/item-actions';
import { ANNOUNCEMENT_STATUS } from '../../shared/labels';
import { PageHeader } from '../../shared/page-header';
import { StateView } from '../../shared/state-view';
import { StatusChip } from '../../shared/status-chip';
import { AnnouncementDialog } from './announcement.dialog';

type Filter = 'ALL' | Announcement['status'];

@Component({
  imports: [DatePipe, ItemActions, MatButton, MatButtonToggleModule, MatIcon, PageHeader, StateView, StatusChip],
  template: `
    <app-page-header heading="Announcements" text="News from the HR team.">
      @if (isHr()) {
        <button matButton="filled" type="button" (click)="edit()"><mat-icon>add</mat-icon>Add announcement</button>
      }
    </app-page-header>

    @if (isHr()) {
      <mat-button-toggle-group class="mb-3" hideSingleSelectionIndicator [value]="filter()" (change)="filter.set($event.value)" aria-label="Filter announcements">
        <mat-button-toggle value="ALL">All</mat-button-toggle>
        <mat-button-toggle value="ACTIVE">Active</mat-button-toggle>
        <mat-button-toggle value="SCHEDULED">Scheduled</mat-button-toggle>
        <mat-button-toggle value="EXPIRED">Expired</mat-button-toggle>
      </mat-button-toggle-group>
    }

    <app-state [loading]="loader.loading()" [hasData]="!!loader.data()" [error]="loader.error()" (retry)="loader.reload()"
               [empty]="items().length === 0" emptyIcon="campaign"
               [emptyText]="filter() === 'ALL' ? 'There are no announcements right now.' : 'No announcement has this status.'">
      <ul class="stack">
        @for (item of items(); track item.id) {
          <li class="card">
            <article class="wrap">
              <div class="title">
                <h2>{{ item.title }}</h2>
                @if (isHr()) { <app-status [label]="status[item.status]" /> }
              </div>
              <p class="muted small">{{ item.startDate | date: 'd MMMM y' }} to {{ item.endDate | date: 'd MMMM y' }}</p>
              <p class="prose">{{ item.content }}</p>
            </article>
            @if (isHr()) {
              <app-item-actions [name]="item.title" (edit)="edit(item)" (remove)="remove(item)" />
            }
          </li>
        }
      </ul>
    </app-state>
  `,
  styles: `
    li { display: flex; align-items: flex-start; gap: 1rem; }
    article { flex: 1; }
    .title { display: flex; flex-wrap: wrap; align-items: center; gap: .35rem .75rem; }
    .prose { margin-top: .6rem; }
    @media (max-width: 575px) {
      li { flex-direction: column; gap: .25rem; }
      app-item-actions { align-self: flex-end; }
    }
  `,
})
export class AnnouncementsPage {
  private readonly api = inject(ApiService);
  private readonly dialog = inject(MatDialog);
  private readonly confirm = inject(ConfirmService);
  private readonly toast = inject(ToastService);

  protected readonly isHr = inject(AuthService).isHr;
  protected readonly status = ANNOUNCEMENT_STATUS;
  protected readonly loader = createLoader(() => this.api.announcements.list());
  protected readonly filter = signal<Filter>('ALL');
  protected readonly items = computed(() =>
    (this.loader.data() ?? []).filter((item) => this.filter() === 'ALL' || item.status === this.filter()));

  protected edit(item?: Announcement): void {
    this.dialog.open(AnnouncementDialog, { data: item, width: '600px' }).afterClosed().subscribe((saved?: Announcement) => {
      if (saved) {
        this.toast.success(item ? 'Announcement updated'
          : saved.status === 'SCHEDULED' ? 'Announcement scheduled' : 'Announcement published and employees notified');
        this.loader.reload();
      }
    });
  }

  protected remove(item: Announcement): void {
    this.confirm.delete('announcement', item.title, () => this.api.announcements.delete(item.id)).subscribe(() => {
      this.toast.success('Announcement deleted');
      this.loader.reload();
    });
  }
}
