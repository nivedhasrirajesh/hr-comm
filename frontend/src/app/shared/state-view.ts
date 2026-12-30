import { Component, input, output } from '@angular/core';
import { MatButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';
import { MatProgressSpinner } from '@angular/material/progress-spinner';

/** Shows a loading, error or empty message, and the content between the tags when there is data. */
@Component({
  selector: 'app-state',
  imports: [MatButton, MatIcon, MatProgressSpinner],
  template: `
    @if (loading() && !hasData()) {
      <div class="box" role="status">
        <mat-spinner diameter="32" /><span class="visually-hidden">Loading</span>
      </div>
    } @else if (error()) {
      <div class="box" role="alert">
        <mat-icon class="bad" aria-hidden="true">cloud_off</mat-icon>
        <p>{{ error() }}</p>
        <button matButton="outlined" type="button" (click)="retry.emit()">Try again</button>
      </div>
    } @else if (empty()) {
      <div class="box">
        <mat-icon aria-hidden="true">{{ emptyIcon() }}</mat-icon>
        <p>{{ emptyText() }}</p>
      </div>
    } @else {
      <ng-content />
    }
  `,
  styles: `
    .box { display: grid; justify-items: center; gap: .6rem; padding: 2.25rem 1rem; text-align: center; color: var(--ink-soft); }
    .bad { color: var(--bad); }
    p { max-width: 44ch; }
  `,
})
export class StateView {
  readonly loading = input(false);
  readonly hasData = input(false);
  readonly error = input('');
  readonly empty = input(false);
  readonly emptyText = input('There is nothing here yet.');
  readonly emptyIcon = input('inbox');
  readonly retry = output<void>();
}
