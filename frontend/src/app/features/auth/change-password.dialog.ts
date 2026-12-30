import { Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { tap } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { ToastService } from '../../core/toast.service';
import { FormDialog } from '../../shared/form-dialog';

@Component({
  imports: [MatButton, MatDialogModule, MatFormFieldModule, MatInput, ReactiveFormsModule],
  template: `
    <h2 mat-dialog-title>Change password</h2>
    <form [formGroup]="form" (ngSubmit)="submit()">
      <mat-dialog-content class="form-content">
        @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
        <mat-form-field appearance="outline">
          <mat-label>Current password</mat-label>
          <input matInput type="password" formControlName="currentPassword" autocomplete="current-password">
          <mat-error>{{ fieldError(form.controls.currentPassword) }}</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>New password</mat-label>
          <input matInput type="password" formControlName="newPassword" autocomplete="new-password">
          <mat-hint>At least 8 characters with a letter and a digit</mat-hint>
          <mat-error>{{ fieldError(form.controls.newPassword) }}</mat-error>
        </mat-form-field>
        <p class="muted small note">You will be signed out and can sign in with the new password.</p>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button matButton type="button" mat-dialog-close>Cancel</button>
        <button matButton="filled" type="submit" [disabled]="saving()">Change password</button>
      </mat-dialog-actions>
    </form>
  `,
  styles: 'mat-form-field { margin-bottom: .5rem; } .note { margin-top: .75rem; }',
})
export class ChangePasswordDialog extends FormDialog {
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);
  private readonly toast = inject(ToastService);

  protected readonly form = inject(NonNullableFormBuilder).group({
    currentPassword: ['', Validators.required],
    newPassword: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });

  protected request() {
    const { currentPassword, newPassword } = this.form.getRawValue();
    return this.api.changePassword(currentPassword, newPassword).pipe(
      tap((response) => {
        this.toast.success(response.message);
        this.auth.logout();
      }),
    );
  }
}
