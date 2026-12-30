import { Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { ApiService } from '../../core/api.service';
import { addDays, earliestOf, todayIso } from '../../core/dates';
import { notInPast, requiredText } from '../../core/errors';
import { Announcement } from '../../core/models';
import { FormDialog } from '../../shared/form-dialog';

@Component({
  imports: [MatButton, MatDialogModule, MatFormFieldModule, MatInput, ReactiveFormsModule],
  template: `
    <h2 mat-dialog-title>{{ item ? 'Edit announcement' : 'Add announcement' }}</h2>
    <form [formGroup]="form" (ngSubmit)="submit()">
      <mat-dialog-content class="form-content form-grid">
        @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
        <mat-form-field class="full" appearance="outline">
          <mat-label>Title</mat-label>
          <input matInput formControlName="title">
          <mat-error>{{ fieldError(form.controls.title) }}</mat-error>
        </mat-form-field>
        <mat-form-field class="full" appearance="outline">
          <mat-label>Content</mat-label>
          <textarea matInput rows="6" formControlName="content"></textarea>
          <mat-error>{{ fieldError(form.controls.content) }}</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" floatLabel="always">
          <mat-label>First day</mat-label>
          <input matInput type="date" formControlName="startDate" [min]="earliest">
          <mat-error>{{ fieldError(form.controls.startDate) }}</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" floatLabel="always">
          <mat-label>Last day</mat-label>
          <input matInput type="date" formControlName="endDate" [min]="form.controls.startDate.value">
          <mat-error>{{ fieldError(form.controls.endDate) }}</mat-error>
        </mat-form-field>
        <p class="full muted small">Employees see the announcement from the first to the last day.</p>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button matButton type="button" mat-dialog-close>Cancel</button>
        <button matButton="filled" type="submit" [disabled]="saving()">Save announcement</button>
      </mat-dialog-actions>
    </form>
  `,
})
export class AnnouncementDialog extends FormDialog {
  private readonly api = inject(ApiService);
  protected readonly item = inject<Announcement | null>(MAT_DIALOG_DATA);
  protected readonly earliest = earliestOf(this.item?.startDate, todayIso());

  protected readonly form = inject(NonNullableFormBuilder).group({
    title: [this.item?.title ?? '', [requiredText, Validators.maxLength(150)]],
    content: [this.item?.content ?? '', [requiredText, Validators.maxLength(4000)]],
    startDate: [this.item?.startDate ?? todayIso(), [Validators.required, notInPast(this.item?.startDate)]],
    endDate: [this.item?.endDate ?? addDays(todayIso(), 14), [Validators.required, notInPast(this.item?.endDate)]],
  });

  protected request() {
    return this.api.announcements.save(this.item?.id, this.form.getRawValue());
  }
}
