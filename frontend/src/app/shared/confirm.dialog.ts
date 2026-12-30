import { Component, Injectable, inject, signal } from '@angular/core';
import { MatButton } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { Observable, filter, map } from 'rxjs';
import { errorMessage } from '../core/errors';

interface ConfirmData { title: string; text: string; action: string; run: () => Observable<unknown>; }

/** Asks before something is deleted, runs the request and stays open when it fails. */
@Component({
  imports: [MatButton, MatDialogModule],
  template: `
    <h2 mat-dialog-title>{{ data.title }}</h2>
    <mat-dialog-content>
      @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
      <p class="wrap">{{ data.text }}</p>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button matButton type="button" mat-dialog-close>Cancel</button>
      <button matButton="filled" class="danger" type="button" [disabled]="busy()" (click)="confirm()">{{ data.action }}</button>
    </mat-dialog-actions>
  `,
  styles: '.danger:not([disabled]) { background: var(--bad); }',
})
export class ConfirmDialog {
  protected readonly data = inject<ConfirmData>(MAT_DIALOG_DATA);
  private readonly dialogRef = inject(MatDialogRef<ConfirmDialog, boolean>);
  protected readonly busy = signal(false);
  protected readonly error = signal('');

  protected confirm(): void {
    this.busy.set(true);
    this.error.set('');
    this.data.run().subscribe({
      next: () => this.dialogRef.close(true),
      error: (problem) => {
        this.error.set(errorMessage(problem));
        this.busy.set(false);
      },
    });
  }
}

@Injectable({ providedIn: 'root' })
export class ConfirmService {
  private readonly dialog = inject(MatDialog);

  /** Emits once, after a confirmed deletion has succeeded. */
  delete(what: string, name: string, run: () => Observable<unknown>, from = 'the portal for everyone'): Observable<void> {
    const data: ConfirmData = {
      title: `Delete this ${what}?`, text: `“${name}” will be removed from ${from}. You cannot undo this.`, action: 'Delete', run,
    };
    return this.dialog.open(ConfirmDialog, { data, width: '440px' }).afterClosed()
      .pipe(filter((done) => done === true), map(() => undefined));
  }
}
