import { Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { ApiService } from '../../core/api.service';
import { requiredText } from '../../core/errors';
import { Resignation } from '../../core/models';
import { FormDialog } from '../../shared/form-dialog';

export interface DecisionData { resignation: Resignation; action: 'approve' | 'reject'; }

@Component({
  imports: [MatButton, MatDialogModule, MatFormFieldModule, MatInput, ReactiveFormsModule],
  template: `
    <h2 mat-dialog-title>{{ approve ? 'Approve this request?' : 'Reject this request?' }}</h2>
    <form [formGroup]="form" (ngSubmit)="submit()">
      <mat-dialog-content class="form-content">
        @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
        <p class="wrap mb-3">
          {{ data.resignation.employeeName }} will see your decision and your comment. You cannot change it later.
        </p>
        <mat-form-field appearance="outline">
          <mat-label>{{ approve ? 'Comment (optional)' : 'Reason for the rejection' }}</mat-label>
          <textarea matInput rows="4" formControlName="comments"></textarea>
          <mat-error>{{ fieldError(form.controls.comments) }}</mat-error>
        </mat-form-field>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button matButton type="button" mat-dialog-close>Cancel</button>
        <button matButton="filled" type="submit" [class.danger]="!approve" [disabled]="saving()">{{ approve ? 'Approve' : 'Reject' }}</button>
      </mat-dialog-actions>
    </form>
  `,
  styles: '.danger:not([disabled]) { background: var(--bad); }',
})
export class DecisionDialog extends FormDialog {
  private readonly api = inject(ApiService);
  protected readonly data = inject<DecisionData>(MAT_DIALOG_DATA);
  protected readonly approve = this.data.action === 'approve';

  protected readonly form = inject(NonNullableFormBuilder).group({
    comments: ['', this.approve ? [Validators.maxLength(1000)] : [requiredText, Validators.maxLength(1000)]],
  });

  protected request() {
    return this.api.decideResignation(this.data.action, this.data.resignation.id, this.form.getRawValue().comments);
  }
}
