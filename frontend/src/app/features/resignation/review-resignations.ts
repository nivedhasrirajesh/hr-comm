import { DatePipe } from '@angular/common';
import { Component, computed, inject, input, linkedSignal } from '@angular/core';
import { MatButton } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatDialog } from '@angular/material/dialog';
import { MatIcon } from '@angular/material/icon';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { createLoader } from '../../core/loader';
import { Resignation } from '../../core/models';
import { ToastService } from '../../core/toast.service';
import { RESIGNATION_STATUS } from '../../shared/labels';
import { PageHeader } from '../../shared/page-header';
import { StateView } from '../../shared/state-view';
import { StatusChip } from '../../shared/status-chip';
import { ApprovalTimeline } from './approval-timeline';
import { MyResignation } from './my-resignation';
import { DecisionDialog, DecisionData } from './decision.dialog';

/** Every request is one row. It opens to show the details, the timeline and the decision buttons. */
@Component({
  selector: 'app-review-resignations',
  imports: [
    ApprovalTimeline, DatePipe, MatButton, MatButtonToggleModule, MatIcon, MyResignation, PageHeader, StateView,
    StatusChip,
  ],
  template: `
    <app-page-header heading="Resignations"
      [text]="isHr() ? 'Requests from all employees. HR reviews them after the manager.' : 'Requests from your team.'" />

    <mat-button-toggle-group class="mb-3" hideSingleSelectionIndicator [value]="show()" (change)="show.set($event.value)" aria-label="Filter requests">
      <mat-button-toggle value="mine">Waiting for me ({{ waitingCount() }})</mat-button-toggle>
      <mat-button-toggle value="all">All requests</mat-button-toggle>
      <mat-button-toggle value="own">My resignation</mat-button-toggle>
    </mat-button-toggle-group>

    @if (show() === 'own') {
      <app-my-resignation [embedded]="true" (submitted)="loader.reload()" />
    } @else {
      <app-state [loading]="loader.loading()" [hasData]="!!loader.data()" [error]="loader.error()" (retry)="loader.reload()"
                 [empty]="items().length === 0" emptyIcon="task_alt"
                 [emptyText]="show() === 'mine' ? 'No request is waiting for your review.' : 'There are no resignation requests.'">
        <ul class="card list">
          @for (item of items(); track item.id) {
            <li>
              <details>
                <summary>
                  <span class="wrap name"><strong>{{ item.employeeName }}</strong> <span class="muted small">{{ item.employeeCode }}</span></span>
                  <span class="wrap small muted department">{{ item.departmentName }}</span>
                  <span class="small muted day">Last day {{ item.lastWorkingDay | date: 'd MMM y' }}</span>
                  <app-status class="state" [label]="status[item.status]" />
                  <mat-icon aria-hidden="true">expand_more</mat-icon>
                </summary>
                <div class="request">
                  <div>
                    <dl>
                      <div><dt>Resignation date</dt><dd>{{ item.resignationDate | date: 'd MMMM y' }}</dd></div>
                      <div><dt>Proposed last working day</dt><dd>{{ item.lastWorkingDay | date: 'd MMMM y' }}</dd></div>
                      <div><dt>Job title</dt><dd>{{ item.designation }}</dd></div>
                      <div><dt>Manager</dt><dd>{{ item.managerName ?? 'None' }}</dd></div>
                      <div class="wide"><dt>Reason</dt><dd class="prose">{{ item.reason }}</dd></div>
                    </dl>
                    @if (item.canDecide) {
                      <div class="buttons">
                        <button matButton="filled" type="button" (click)="decide(item, 'approve')">Approve</button>
                        <button matButton="outlined" class="danger-text" type="button" (click)="decide(item, 'reject')">Reject</button>
                      </div>
                    }
                  </div>
                  <app-approval-timeline [resignation]="item" />
                </div>
              </details>
            </li>
          }
        </ul>
      </app-state>
    }
  `,
  styleUrls: ['./resignation.scss', './request-list.scss'],
})
export class ReviewResignations {
  private readonly api = inject(ApiService);
  private readonly dialog = inject(MatDialog);
  private readonly toast = inject(ToastService);

  readonly startWithOwn = input(false);

  protected readonly isHr = inject(AuthService).isHr;
  protected readonly status = RESIGNATION_STATUS;
  protected readonly loader = createLoader(() => this.api.resignations(false));
  protected readonly show = linkedSignal<'mine' | 'all' | 'own'>(() => (this.startWithOwn() ? 'own' : 'mine'));
  private readonly waiting = computed(() => (this.loader.data() ?? []).filter((item) => item.canDecide));
  protected readonly waitingCount = computed(() => this.waiting().length);
  protected readonly items = computed(() => (this.show() === 'mine' ? this.waiting() : this.loader.data() ?? []));

  protected decide(resignation: Resignation, action: 'approve' | 'reject'): void {
    const data: DecisionData = { resignation, action };
    this.dialog.open(DecisionDialog, { data, width: '520px' }).afterClosed().subscribe((saved) => {
      if (saved) {
        this.toast.success(action === 'approve' ? 'Request approved' : 'Request rejected');
        this.loader.reload();
      }
    });
  }
}
