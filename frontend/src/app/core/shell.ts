import { BreakpointObserver } from '@angular/cdk/layout';
import { Component, computed, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { MatIconButton } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIcon } from '@angular/material/icon';
import { MatMenu, MatMenuItem, MatMenuTrigger } from '@angular/material/menu';
import { MatSidenav, MatSidenavContainer, MatSidenavContent } from '@angular/material/sidenav';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { map } from 'rxjs';
import { ChangePasswordDialog } from '../features/auth/change-password.dialog';
import { NotificationBell } from '../features/notifications/notification-bell';
import { Logo } from '../shared/logo';
import { ROLE_LABELS } from '../shared/labels';
import { AuthService } from './auth.service';
import { RoleName } from './models';

interface NavItem { label: string; icon: string; link: string; roles?: RoleName[]; }

const NAV_ITEMS: NavItem[] = [
  { label: 'Dashboard', icon: 'space_dashboard', link: '/dashboard' },
  { label: 'Employees', icon: 'groups', link: '/admin/employees', roles: ['HR_ADMIN'] },
  { label: 'Calendar', icon: 'calendar_month', link: '/calendar' },
  { label: 'Events', icon: 'event', link: '/events' },
  { label: 'Announcements', icon: 'campaign', link: '/announcements' },
  { label: 'Daily thoughts', icon: 'format_quote', link: '/admin/thoughts', roles: ['HR_ADMIN'] },
  { label: 'Resignation', icon: 'assignment', link: '/resignation', roles: ['EMPLOYEE'] },
  { label: 'Resignations', icon: 'assignment', link: '/resignation', roles: ['MANAGER', 'HR_ADMIN'] },
  { label: 'AI assistant', icon: 'forum', link: '/assistant' },
];

/** Header, sidebar and content area around every signed-in page. */
@Component({
  imports: [
    Logo, MatIcon, MatIconButton, MatMenu, MatMenuItem, MatMenuTrigger, MatSidenav, MatSidenavContainer,
    MatSidenavContent, NotificationBell, RouterLink, RouterLinkActive, RouterOutlet,
  ],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
})
export class Shell {
  private readonly auth = inject(AuthService);
  private readonly dialog = inject(MatDialog);

  protected readonly user = this.auth.user;
  protected readonly roleLabels = ROLE_LABELS;
  protected readonly isSmall = toSignal(
    inject(BreakpointObserver).observe('(max-width: 991px)').pipe(map((state) => state.matches)),
    { requireSync: true },
  );
  protected readonly navItems = computed(() => {
    const role = this.auth.role();
    return NAV_ITEMS.filter((item) => !item.roles || (role !== null && item.roles.includes(role)));
  });
  protected readonly initials = computed(() =>
    (this.user()?.fullName ?? '').split(/\s+/).filter(Boolean)
      .filter((_, i, all) => i === 0 || i === all.length - 1)
      .map((part) => part[0].toUpperCase()).join(''));

  protected changePassword(): void {
    this.dialog.open(ChangePasswordDialog, { width: '440px' });
  }

  protected logout(): void {
    this.auth.logout();
  }
}
