import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton, MatIconButton } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIcon } from '@angular/material/icon';
import { MatInput } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { applyServerErrors, fieldError, isReady, requiredText } from '../../core/errors';
import { AuthLayout } from './auth-layout';

@Component({
  imports: [AuthLayout, MatButton, MatFormFieldModule, MatIcon, MatIconButton, MatInput, ReactiveFormsModule, RouterLink],
  template: `
    <app-auth-layout>
      <h1>Sign in</h1>
      <p class="muted">Use your employee ID or your work email.</p>

      <form [formGroup]="form" (ngSubmit)="submit()">
        @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
        <mat-form-field appearance="outline">
          <mat-label>Employee ID or email</mat-label>
          <input matInput formControlName="identifier" autocomplete="username" autocapitalize="none" spellcheck="false">
          <mat-error>{{ fieldError(form.controls.identifier) }}</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Password</mat-label>
          <input matInput formControlName="password" [type]="visible() ? 'text' : 'password'" autocomplete="current-password">
          <button matIconButton matSuffix type="button" [attr.aria-label]="visible() ? 'Hide password' : 'Show password'"
                  (click)="visible.set(!visible())">
            <mat-icon>{{ visible() ? 'visibility_off' : 'visibility' }}</mat-icon>
          </button>
          <mat-error>{{ fieldError(form.controls.password) }}</mat-error>
        </mat-form-field>
        <a class="plain-link small" routerLink="/forgot-password">Forgot password?</a>
        <button matButton="filled" type="submit" [disabled]="busy()">{{ busy() ? 'Signing in…' : 'Sign in' }}</button>
      </form>
    </app-auth-layout>
  `,
  styles: `
    h1 + p { margin: .35rem 0 1.75rem; }
    form { display: grid; gap: .5rem; }
    a { justify-self: end; margin-top: -.25rem; }
    button[type=submit] { height: 48px; margin-top: .75rem; }
  `,
})
export class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  /** Filled from the address: /login?returnUrl=/events */
  readonly returnUrl = input<string>();

  protected readonly fieldError = fieldError;
  protected readonly busy = signal(false);
  protected readonly visible = signal(false);
  protected readonly error = signal('');
  protected readonly form = inject(NonNullableFormBuilder).group({
    identifier: ['', requiredText],
    password: ['', Validators.required],
  });

  protected submit(): void {
    if (!isReady(this.form) || this.busy()) {
      return;
    }
    this.busy.set(true);
    this.error.set('');
    const { identifier, password } = this.form.getRawValue();
    this.auth.login(identifier, password).subscribe({
      next: () => {
        const url = this.returnUrl();
        // Only follow addresses inside this app.
        void this.router.navigateByUrl(url && /^\/(?!\/)/.test(url) ? url : '/dashboard');
      },
      error: (problem) => {
        this.error.set(applyServerErrors(this.form, problem));
        this.busy.set(false);
      },
    });
  }
}
