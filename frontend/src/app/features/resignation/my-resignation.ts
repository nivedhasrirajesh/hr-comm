import { DatePipe } from '@angular/common';
import { Component, computed, inject, input, output, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormGroupDirective, NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { ApiService } from '../../core/api.service';
import { addDays, daysBetween, todayIso } from '../../core/dates';
import { applyServerErrors, fieldError, isReady, requiredText } from '../../core/errors';
import { createLoader } from '../../core/loader';
import { ToastService } from '../../core/toast.service';
import { RESIGNATION_STATUS } from '../../shared/labels';
import { PageHeader } from '../../shared/page-header';
import { StateView } from '../../shared/state-view';
import { StatusChip } from '../../shared/status-chip';
import { ApprovalTimeline } from './approval-timeline';

const NOTICE_DAYS = 30;

@Component({
  selector: 'app-my-resignation',
  imports: [
    ApprovalTimeline, DatePipe, MatButton, MatFormFieldModule, MatInput, PageHeader, ReactiveFormsModule, StateView,
    StatusChip,
  ],
  templateUrl: './my-resignation.html',
  styleUrl: './resignation.scss',
})
export class MyResignation {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);

  /** True inside the review page, which has its own title. */
  readonly embedded = input(false);
  readonly submitted = output<void>();

  protected readonly loader = createLoader(() => this.api.resignations(true));
  protected readonly status = RESIGNATION_STATUS;
  protected readonly fieldError = fieldError;
  protected readonly noticeDays = NOTICE_DAYS;
  protected readonly today = todayIso();
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  /** A new request is possible when no earlier one is waiting or approved for a coming day. */
  protected readonly canSubmit = computed(() => (this.loader.data() ?? []).every((item) =>
    item.status === 'REJECTED' || (item.status === 'APPROVED' && item.lastWorkingDay < this.today)));

  protected readonly form = inject(NonNullableFormBuilder).group({
    reason: ['', [requiredText, Validators.maxLength(2000)]],
    resignationDate: [this.today, Validators.required],
    lastWorkingDay: [addDays(this.today, NOTICE_DAYS), Validators.required],
  });
  private readonly formValue = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });
  protected readonly shortNotice = computed(() => {
    const { resignationDate, lastWorkingDay } = this.formValue();
    if (!resignationDate || !lastWorkingDay) return false;
    const days = daysBetween(resignationDate, lastWorkingDay);
    return days > 0 && days < NOTICE_DAYS;
  });

  protected submit(directive: FormGroupDirective): void {
    if (!isReady(this.form) || this.saving()) {
      return;
    }
    this.saving.set(true);
    this.error.set('');
    this.api.submitResignation(this.form.getRawValue()).subscribe({
      next: () => {
        this.saving.set(false);
        directive.resetForm();
        this.toast.success('Your resignation request was submitted');
        this.loader.reload();
        this.submitted.emit();
      },
      error: (problem) => {
        this.saving.set(false);
        this.error.set(applyServerErrors(this.form, problem));
      },
    });
  }
}
