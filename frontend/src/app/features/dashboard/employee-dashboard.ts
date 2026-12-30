import { DatePipe } from '@angular/common';
import { Component, computed, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatIconButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { createLoader } from '../../core/loader';
import { DateBlock } from '../../shared/date-block';
import { RESIGNATION_STATUS } from '../../shared/labels';
import { StateView } from '../../shared/state-view';
import { StatusChip } from '../../shared/status-chip';
import { MyNotesCard } from './my-notes-card';
import { SummaryCard } from './summary-card';

/** The dashboard of employees and managers. */
@Component({
  selector: 'app-employee-dashboard',
  imports: [DateBlock, DatePipe, FormsModule, MatIcon, MatIconButton, MyNotesCard, RouterLink, StateView, StatusChip, SummaryCard],
  templateUrl: './employee-dashboard.html',
  styleUrl: './employee-dashboard.scss',
})
export class EmployeeDashboard {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthService);

  protected readonly loader = createLoader(() => this.api.dashboard());
  protected readonly isManager = computed(() => this.auth.role() === 'MANAGER');
  protected readonly resignationStatus = RESIGNATION_STATUS;
  protected question = '';

  protected ask(): void {
    const question = this.question.trim();
    void this.router.navigate(['/assistant'], { state: question ? { question } : {} });
  }
}
