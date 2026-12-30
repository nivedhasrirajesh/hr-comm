import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { applyServerErrors, fieldError, isReady, requiredText } from '../../core/errors';
import { AuthLayout } from './auth-layout';

@Component({
  imports: [AuthLayout, MatButton, MatFormFieldModule, MatInput, ReactiveFormsModule, RouterLink],
  template: `
    <app-auth-layout>
      <h1>Forgot your password?</h1>
      @if (sent()) {
        <p class="muted" role="status">{{ sent() }} They will contact you and set a new password.</p>
      } @else {
        <p class="muted">Enter your employee ID or email. We will ask the HR team to reset your password.</p>
        <form [formGroup]="form" (ngSubmit)="submit()">
          @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
          <mat-form-field appearance="outline">
            <mat-label>Employee ID or email</mat-label>
            <input matInput formControlName="identifier" autocomplete="username" autocapitalize="none" spellcheck="false">
            <mat-error>{{ fieldError(form.controls.identifier) }}</mat-error>
          </mat-form-field>
          <button matButton="filled" type="submit" [disabled]="busy()">Send request</button>
        </form>
      }
      <a class="plain-link" routerLink="/login">Back to sign in</a>
    </app-auth-layout>
  `,
  styles: `
    h1 + p { margin: .5rem 0 1.75rem; }
    form { display: grid; gap: .5rem; margin-bottom: 1.5rem; }
    button { height: 48px; }
  `,
})
export class ForgotPasswordPage {
  private readonly api = inject(ApiService);
  protected readonly fieldError = fieldError;
  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly sent = signal('');
  protected readonly form = inject(NonNullableFormBuilder).group({ identifier: ['', requiredText] });

  protected submit(): void {
    if (!isReady(this.form) || this.busy()) {
      return;
    }
    this.busy.set(true);
    this.error.set('');
    this.api.requestPasswordReset(this.form.getRawValue().identifier).subscribe({
      next: (response) => this.sent.set(response.message),
      error: (problem) => {
        this.error.set(applyServerErrors(this.form, problem));
        this.busy.set(false);
      },
    });
  }
}
