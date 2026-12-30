import { Component, computed, inject } from '@angular/core';
import { AuthService } from '../../core/auth.service';
import { PageHeader } from '../../shared/page-header';
import { EmployeeDashboard } from './employee-dashboard';
import { HrDashboardView } from './hr-dashboard';

/** Greets the user and shows the dashboard that fits the role. */
@Component({
  imports: [EmployeeDashboard, HrDashboardView, PageHeader],
  template: `
    <app-page-header [heading]="greeting()" [text]="isHr() ? 'Here is what is happening across the company.' : 'Here is what is coming up.'" />
    @if (isHr()) { <app-hr-dashboard /> } @else { <app-employee-dashboard /> }
  `,
})
export class DashboardPage {
  private readonly auth = inject(AuthService);
  protected readonly isHr = this.auth.isHr;
  protected readonly greeting = computed(() => {
    const hour = new Date().getHours();
    const time = hour < 12 ? 'Good morning' : hour < 18 ? 'Good afternoon' : 'Good evening';
    return `${time}, ${this.auth.user()?.fullName.split(' ')[0] ?? ''}`;
  });
}
