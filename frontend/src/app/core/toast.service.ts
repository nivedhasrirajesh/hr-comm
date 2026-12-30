import { Injectable, inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { errorMessage } from './errors';

@Injectable({ providedIn: 'root' })
export class ToastService {
  private readonly snackBar = inject(MatSnackBar);

  success(message: string): void {
    this.snackBar.open(message, undefined, { duration: 3500 });
  }

  error(problem: unknown): void {
    this.snackBar.open(errorMessage(problem), 'Close', { duration: 8000, panelClass: 'snack-error' });
  }
}
