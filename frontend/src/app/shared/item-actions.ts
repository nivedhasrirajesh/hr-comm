import { Component, input, output } from '@angular/core';
import { MatIconButton } from '@angular/material/button';
import { MatIcon } from '@angular/material/icon';

/** The edit and delete buttons that HR sees next to an item, and everyone next to their own notes. */
@Component({
  selector: 'app-item-actions',
  imports: [MatIcon, MatIconButton],
  template: `
    @if (canEdit()) {
      <button matIconButton type="button" [attr.aria-label]="'Edit ' + name()" (click)="edit.emit()"><mat-icon>edit</mat-icon></button>
    }
    @if (canDelete()) {
      <button matIconButton type="button" [attr.aria-label]="'Delete ' + name()" (click)="remove.emit()"><mat-icon>delete</mat-icon></button>
    }
  `,
  styles: ':host { display: inline-flex; flex-shrink: 0; color: var(--ink-soft); }',
})
export class ItemActions {
  readonly name = input.required<string>();
  readonly canEdit = input(true);
  readonly canDelete = input(true);
  readonly edit = output<void>();
  readonly remove = output<void>();
}
