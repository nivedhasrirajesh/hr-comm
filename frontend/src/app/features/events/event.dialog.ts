import { Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { ApiService } from '../../core/api.service';
import { earliestOf, nowIso } from '../../core/dates';
import { notInPast, requiredText } from '../../core/errors';
import { CompanyEvent } from '../../core/models';
import { FormDialog } from '../../shared/form-dialog';

@Component({
  imports: [MatButton, MatDialogModule, MatFormFieldModule, MatInput, ReactiveFormsModule],
  template: `
    <h2 mat-dialog-title>{{ event ? 'Edit event' : 'Add event' }}</h2>
    <form [formGroup]="form" (ngSubmit)="submit()">
      <mat-dialog-content class="form-content form-grid">
        @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
        <mat-form-field class="full" appearance="outline">
          <mat-label>Title</mat-label>
          <input matInput formControlName="title">
          <mat-error>{{ fieldError(form.controls.title) }}</mat-error>
        </mat-form-field>
        <mat-form-field class="full" appearance="outline">
          <mat-label>Venue</mat-label>
          <input matInput formControlName="venue">
          <mat-error>{{ fieldError(form.controls.venue) }}</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" floatLabel="always">
          <mat-label>Start</mat-label>
          <input matInput type="datetime-local" formControlName="startAt" [min]="earliest">
          <mat-error>{{ fieldError(form.controls.startAt) }}</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" floatLabel="always">
          <mat-label>End</mat-label>
          <input matInput type="datetime-local" formControlName="endAt" [min]="form.controls.startAt.value">
          <mat-error>{{ fieldError(form.controls.endAt) }}</mat-error>
        </mat-form-field>
        <mat-form-field class="full" appearance="outline">
          <mat-label>Description</mat-label>
          <textarea matInput rows="4" formControlName="description"></textarea>
          <mat-error>{{ fieldError(form.controls.description) }}</mat-error>
        </mat-form-field>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button matButton type="button" mat-dialog-close>Cancel</button>
        <button matButton="filled" type="submit" [disabled]="saving()">Save event</button>
      </mat-dialog-actions>
    </form>
  `,
})
export class EventDialog extends FormDialog {
  private readonly api = inject(ApiService);
  protected readonly event = inject<CompanyEvent | null>(MAT_DIALOG_DATA);
  // The date-time input needs "2026-01-31T10:00" without seconds.
  private readonly startAt = this.event?.startAt.slice(0, 16);
  private readonly endAt = this.event?.endAt.slice(0, 16);
  protected readonly earliest = earliestOf(this.startAt, nowIso());

  protected readonly form = inject(NonNullableFormBuilder).group({
    title: [this.event?.title ?? '', [requiredText, Validators.maxLength(150)]],
    venue: [this.event?.venue ?? '', [requiredText, Validators.maxLength(150)]],
    startAt: [this.startAt ?? '', [Validators.required, notInPast(this.startAt)]],
    endAt: [this.endAt ?? '', [Validators.required, notInPast(this.endAt)]],
    description: [this.event?.description ?? '', [requiredText, Validators.maxLength(2000)]],
  });

  protected request() {
    return this.api.events.save(this.event?.id, this.form.getRawValue());
  }
}
