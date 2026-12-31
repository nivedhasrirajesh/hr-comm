import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIcon } from '@angular/material/icon';
import { MatInput } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { forkJoin } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { todayIso } from '../../core/dates';
import { createLoader } from '../../core/loader';
import { RoleName, User } from '../../core/models';
import { ToastService } from '../../core/toast.service';
import { ItemActions } from '../../shared/item-actions';
import { ROLE_LABELS } from '../../shared/labels';
import { PageHeader } from '../../shared/page-header';
import { StateView } from '../../shared/state-view';
import { StatusChip } from '../../shared/status-chip';
import { attentionOf, byAttention, isLeavingSoon } from './attention';
import { EmployeeDialog, EmployeeDialogData } from './employee.dialog';

@Component({
  imports: [
    DatePipe, FormsModule, ItemActions, MatButton, MatFormFieldModule, MatIcon, MatInput, MatSelectModule, PageHeader, StateView,
    StatusChip,
  ],
  templateUrl: './employees.page.html',
  styleUrl: './employees.page.scss',
})
export class EmployeesPage {
  private readonly api = inject(ApiService);
  private readonly dialog = inject(MatDialog);
  private readonly toast = inject(ToastService);

  protected readonly loader = createLoader(() => forkJoin({
    users: this.api.users.list(), roles: this.api.roles(), departments: this.api.departments(),
  }));
  protected readonly roleLabels = ROLE_LABELS;
  protected readonly active = { text: 'Active', tone: 'good' } as const;
  protected readonly inactive = { text: 'Inactive', tone: 'neutral' } as const;

  protected readonly today = todayIso();
  protected readonly attentionOf = attentionOf;
  protected readonly isLeavingSoon = isLeavingSoon;
  protected readonly passwordRequest = { text: 'Password reset requested', tone: 'warn' } as const;

  protected readonly search = signal('');
  protected readonly role = signal<RoleName | ''>('');
  protected readonly users = computed(() => {
    const text = this.search().trim().toLowerCase();
    return (this.loader.data()?.users ?? []).filter((user) =>
      (!this.role() || user.role === this.role())
      && `${user.fullName} ${user.employeeCode} ${user.email} ${user.designation} ${user.departmentName}`.toLowerCase().includes(text))
      .sort(byAttention(this.today));
  });

  protected edit(user?: User): void {
    const lists = this.loader.data();
    if (!lists) {
      return;
    }
    const data: EmployeeDialogData = { user, ...lists };
    this.dialog.open(EmployeeDialog, { data, width: '680px' }).afterClosed().subscribe((saved) => {
      if (saved) {
        this.toast.success(user ? 'Employee updated' : 'Employee added');
        this.loader.reload();
      }
    });
  }
}
