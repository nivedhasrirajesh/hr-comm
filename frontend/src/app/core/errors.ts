import { HttpErrorResponse } from '@angular/common/http';
import { AbstractControl, FormGroup, ValidationErrors, ValidatorFn } from '@angular/forms';
import { nowIso, todayIso } from './dates';

/** The text that a user should see for a failed request. */
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (typeof error.error?.message === 'string') {
      return error.error.message;
    }
    if (error.status === 0 || error.status >= 502) {
      return 'The server cannot be reached. Check your connection and try again.';
    }
  }
  return 'Something went wrong. Please try again.';
}

/**
 * Shows the field errors of the server next to their inputs.
 * Returns the general message, or an empty text when a field already shows the problem.
 */
export function applyServerErrors(form: FormGroup, error: unknown): string {
  const fields: Record<string, string> = error instanceof HttpErrorResponse ? error.error?.fieldErrors ?? {} : {};
  let shown = false;
  for (const [name, message] of Object.entries(fields)) {
    const control = form.get(name);
    if (control) {
      control.setErrors({ server: message });
      control.markAsTouched();
      shown = true;
    }
  }
  return shown ? '' : errorMessage(error);
}

/**
 * Marks every field as visited and checks it again. Checking again clears old server errors:
 * a wrong end date can also be solved by changing the start date.
 */
export function isReady(form: FormGroup): boolean {
  for (const control of Object.values(form.controls)) {
    if (control.enabled) {
      control.updateValueAndValidity();
    }
  }
  form.markAllAsTouched();
  return form.valid;
}

/** Like Validators.required, but text made of spaces only is also refused. */
export function requiredText(control: AbstractControl): ValidationErrors | null {
  return typeof control.value === 'string' && control.value.trim() ? null : { required: true };
}

/**
 * Refuses days and times before now. The original value of an existing item stays allowed,
 * so that its text can still be corrected later. Works for "2026-01-31" and "2026-01-31T10:00".
 */
export function notInPast(original?: string): ValidatorFn {
  return (control) => {
    const value: string = control.value ?? '';
    const earliest = value.includes('T') ? nowIso() : todayIso();
    return value && value !== original && value < earliest ? { past: true } : null;
  };
}

/** One short message for the first problem of a form field. */
export function fieldError(control: AbstractControl): string {
  const errors = control.errors;
  if (!errors) return '';
  if (errors['server']) return errors['server'];
  if (errors['required']) return 'This field is required';
  if (errors['email']) return 'Enter a valid email address';
  if (errors['maxlength']) return `Use at most ${errors['maxlength'].requiredLength} characters`;
  if (errors['minlength']) return `Use at least ${errors['minlength'].requiredLength} characters`;
  if (errors['past']) return control.value.includes('T') ? 'This time has already passed' : 'Choose today or a later day';
  if (errors['pattern']) return 'Use 3 to 20 letters, digits or hyphens';
  return 'Check this value';
}
