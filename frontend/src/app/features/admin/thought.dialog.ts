import { Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { ApiService } from '../../core/api.service';
import { todayIso } from '../../core/dates';
import { notInPast, requiredText } from '../../core/errors';
import { Thought } from '../../core/models';
import { FormDialog } from '../../shared/form-dialog';

@Component({
  imports: [MatButton, MatDialogModule, MatFormFieldModule, MatInput, ReactiveFormsModule],
  template: `
    <h2 mat-dialog-title>{{ thought ? 'Edit thought' : 'Add thought' }}</h2>
    <form [formGroup]="form" (ngSubmit)="submit()">
      <mat-dialog-content class="form-content form-grid">
        @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
        <mat-form-field class="full" appearance="outline">
          <mat-label>Thought</mat-label>
          <textarea matInput rows="3" formControlName="content"></textarea>
          <mat-error>{{ fieldError(form.controls.content) }}</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Author (optional)</mat-label>
          <input matInput formControlName="author">
          <mat-error>{{ fieldError(form.controls.author) }}</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" floatLabel="always">
          <mat-label>Date</mat-label>
          <input matInput type="date" formControlName="date" [min]="today">
          <mat-error>{{ fieldError(form.controls.date) }}</mat-error>
        </mat-form-field>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button matButton type="button" mat-dialog-close>Cancel</button>
        <button matButton="filled" type="submit" [disabled]="saving()">Save thought</button>
      </mat-dialog-actions>
    </form>
  `,
})
export class ThoughtDialog extends FormDialog {
  private readonly api = inject(ApiService);
  protected readonly thought = inject<Thought | null>(MAT_DIALOG_DATA);
  protected readonly today = todayIso();

  protected readonly form = inject(NonNullableFormBuilder).group({
    content: [this.thought?.content ?? '', [requiredText, Validators.maxLength(500)]],
    author: [this.thought?.author ?? '', Validators.maxLength(100)],
    date: [this.thought?.date ?? '', [Validators.required, notInPast()]],
  });

  protected request() {
    return this.api.thoughts.save(this.thought?.id, this.form.getRawValue());
  }
}
