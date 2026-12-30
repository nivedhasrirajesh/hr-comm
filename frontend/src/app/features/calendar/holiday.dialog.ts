import { Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MatCheckbox } from '@angular/material/checkbox';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ApiService } from '../../core/api.service';
import { earliestOf, todayIso } from '../../core/dates';
import { notInPast, requiredText } from '../../core/errors';
import { Holiday, HolidayType } from '../../core/models';
import { FormDialog } from '../../shared/form-dialog';

@Component({
  imports: [MatButton, MatCheckbox, MatDialogModule, MatFormFieldModule, MatInput, MatSelectModule, ReactiveFormsModule],
  template: `
    <h2 mat-dialog-title>{{ holiday ? 'Edit holiday' : 'Add holiday' }}</h2>
    <form [formGroup]="form" (ngSubmit)="submit()">
      <mat-dialog-content class="form-content form-grid">
        @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
        <mat-form-field class="full" appearance="outline">
          <mat-label>Name</mat-label>
          <input matInput formControlName="name">
          <mat-error>{{ fieldError(form.controls.name) }}</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" floatLabel="always">
          <mat-label>Date</mat-label>
          <input matInput type="date" formControlName="date" [min]="earliest">
          <mat-error>{{ fieldError(form.controls.date) }}</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Type</mat-label>
          <mat-select formControlName="type">
            <mat-option value="PUBLIC">Public</mat-option>
            <mat-option value="OPTIONAL">Optional</mat-option>
          </mat-select>
        </mat-form-field>
        <mat-form-field class="full" appearance="outline">
          <mat-label>Description (optional)</mat-label>
          <textarea matInput rows="3" formControlName="description"></textarea>
          <mat-error>{{ fieldError(form.controls.description) }}</mat-error>
        </mat-form-field>
        <mat-checkbox class="full" formControlName="published">Published: everyone can see this holiday</mat-checkbox>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button matButton type="button" mat-dialog-close>Cancel</button>
        <button matButton="filled" type="submit" [disabled]="saving()">Save holiday</button>
      </mat-dialog-actions>
    </form>
  `,
})
export class HolidayDialog extends FormDialog {
  private readonly api = inject(ApiService);
  protected readonly holiday = inject<Holiday | null>(MAT_DIALOG_DATA);
  protected readonly earliest = earliestOf(this.holiday?.date, todayIso());

  protected readonly form = inject(NonNullableFormBuilder).group({
    name: [this.holiday?.name ?? '', [requiredText, Validators.maxLength(120)]],
    date: [this.holiday?.date ?? '', [Validators.required, notInPast(this.holiday?.date)]],
    type: [this.holiday?.type ?? ('PUBLIC' as HolidayType), Validators.required],
    description: [this.holiday?.description ?? '', Validators.maxLength(500)],
    published: [this.holiday?.published ?? true],
  });

  protected request() {
    return this.api.holidays.save(this.holiday?.id, this.form.getRawValue());
  }
}
