import { Directive, inject, signal } from '@angular/core';
import { FormGroup } from '@angular/forms';
import { MatDialogRef } from '@angular/material/dialog';
import { Observable } from 'rxjs';
import { applyServerErrors, fieldError, isReady } from '../core/errors';

/** Shared behaviour of all dialogs that contain a form: validate, save, show errors, close. */
@Directive()
export abstract class FormDialog {
  protected readonly dialogRef = inject(MatDialogRef);
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  protected readonly fieldError = fieldError;

  protected abstract readonly form: FormGroup;
  /** The request that saves the form. */
  protected abstract request(): Observable<unknown>;

  protected submit(): void {
    if (!isReady(this.form) || this.saving()) {
      return;
    }
    this.saving.set(true);
    this.error.set('');
    this.request().subscribe({
      next: (result) => this.dialogRef.close(result ?? true),
      error: (problem) => {
        this.error.set(applyServerErrors(this.form, problem));
        this.saving.set(false);
      },
    });
  }
}
