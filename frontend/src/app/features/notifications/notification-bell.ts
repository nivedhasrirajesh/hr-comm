import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatBadge } from '@angular/material/badge';
import { MatIconButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatMenu, MatMenuItem, MatMenuTrigger } from '@angular/material/menu';
import { NavigationEnd, Router } from '@angular/router';
import { EMPTY, Subject, catchError, filter, merge, switchMap, timer } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { AppNotification, NotificationList } from '../../core/models';
import { ToastService } from '../../core/toast.service';

const REFRESH_EVERY_MS = 60_000;

@Component({
  selector: 'app-notification-bell',
  imports: [DatePipe, MatBadge, MatIcon, MatIconButton, MatMenu, MatMenuItem, MatMenuTrigger],
  template: `
    <button matIconButton type="button" [matMenuTriggerFor]="menu"
            [attr.aria-label]="'Notifications, ' + list().unreadCount + ' unread'" (menuOpened)="refresh$.next()">
      <mat-icon [matBadge]="list().unreadCount > 99 ? '99+' : list().unreadCount" [matBadgeHidden]="list().unreadCount === 0" aria-hidden="true">notifications</mat-icon>
    </button>
    <mat-menu #menu="matMenu" class="notification-menu" xPosition="before">
      <h2 class="head" (click)="$event.stopPropagation()">Notifications</h2>
      @if (list().unreadCount > 0) {
        <button mat-menu-item type="button" (click)="$event.stopPropagation(); markAllRead()">
          <mat-icon>done_all</mat-icon><span>Mark all as read</span>
        </button>
      }
      @for (item of list().items; track item.id) {
        <button mat-menu-item type="button" class="item" (click)="open(item)">
          <span class="line">
            <span class="dot" [class.unread]="!item.read" aria-hidden="true"></span>
            <span class="body">
              <strong>{{ item.title }}@if (!item.read) {<span class="visually-hidden"> (unread)</span>}</strong>
              <span>{{ item.message }}</span>
              <small>{{ item.createdAt | date: 'd MMM, HH:mm' }}</small>
            </span>
          </span>
        </button>
      } @empty {
        <p class="none">You have no notifications.</p>
      }
    </mat-menu>
  `,
  styles: `
    .head { padding: .75rem 1rem .5rem; }
    .none { padding: .5rem 1rem 1.25rem; color: var(--ink-soft); }
    .item { height: auto; padding-top: .7rem; padding-bottom: .7rem; border-top: 1px solid var(--line); }
    .line { display: flex; gap: .7rem; }
    .dot { width: 8px; height: 8px; margin-top: .4rem; border-radius: 50%; flex-shrink: 0; }
    .unread { background: var(--brand); }
    .body { display: grid; gap: .1rem; line-height: 1.4; font-size: .9375rem; white-space: normal; overflow-wrap: anywhere; letter-spacing: 0; font-weight: 400; }
    small { color: var(--ink-soft); }
  `,
})
export class NotificationBell {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  protected readonly refresh$ = new Subject<void>();
  protected readonly list = signal<NotificationList>({ unreadCount: 0, items: [] });

  constructor() {
    const pageChanges = this.router.events.pipe(filter((event) => event instanceof NavigationEnd));
    merge(timer(0, REFRESH_EVERY_MS), pageChanges, this.refresh$).pipe(
      // A failed refresh is not worth a message: the next one comes soon.
      switchMap(() => this.api.notifications().pipe(catchError(() => EMPTY))),
      takeUntilDestroyed(inject(DestroyRef)),
    ).subscribe((list) => this.list.set(list));
  }

  protected open(item: AppNotification): void {
    if (!item.read) {
      this.api.markNotificationRead(item.id).subscribe({ next: () => this.refresh$.next(), error: () => undefined });
    }
    void this.router.navigateByUrl(item.link);
  }

  protected markAllRead(): void {
    this.api.markAllNotificationsRead().subscribe({
      next: () => this.refresh$.next(),
      error: (problem) => this.toast.error(problem),
    });
  }
}
