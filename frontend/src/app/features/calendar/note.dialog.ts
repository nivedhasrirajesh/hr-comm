import { Component, inject } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { ApiService } from '../../core/api.service';
import { requiredText } from '../../core/errors';
import { CalendarNote, NoteColor } from '../../core/models';
import { FormDialog } from '../../shared/form-dialog';

export interface NoteDialogData { note?: CalendarNote; date: string; }

@Component({
  imports: [MatButton, MatDialogModule, MatFormFieldModule, MatInput, ReactiveFormsModule],
  template: `
    <h2 mat-dialog-title>{{ data.note ? 'Edit note' : 'Add note' }}</h2>
    <form [formGroup]="form" (ngSubmit)="submit()">
      <mat-dialog-content class="form-content form-grid">
        @if (error()) { <p class="form-error" role="alert">{{ error() }}</p> }
        <mat-form-field class="full" appearance="outline">
          <mat-label>Title</mat-label>
          <input matInput formControlName="title">
          <mat-error>{{ fieldError(form.controls.title) }}</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" floatLabel="always">
          <mat-label>Date</mat-label>
          <input matInput type="date" formControlName="date">
          <mat-error>{{ fieldError(form.controls.date) }}</mat-error>
        </mat-form-field>
        <mat-form-field appearance="outline" floatLabel="always">
          <mat-label>Time (optional)</mat-label>
          <input matInput type="time" formControlName="time">
          <mat-error>{{ fieldError(form.controls.time) }}</mat-error>
        </mat-form-field>
        <mat-form-field class="full" appearance="outline">
          <mat-label>Details (optional)</mat-label>
          <textarea matInput rows="3" formControlName="details"></textarea>
          <mat-error>{{ fieldError(form.controls.details) }}</mat-error>
        </mat-form-field>
        <fieldset class="full">
          <legend>Colour</legend>
          @for (color of colors; track color.value) {
            <label [class]="'note-' + color.value">
              <input type="radio" formControlName="color" [value]="color.value"><span>{{ color.name }}</span>
            </label>
          }
        </fieldset>
        <p class="full muted small">Only you can see this note. You get a reminder one hour before, or at 8:00 when there is no time.</p>
      </mat-dialog-content>
      <mat-dialog-actions align="end">
        <button matButton type="button" mat-dialog-close>Cancel</button>
        <button matButton="filled" type="submit" [disabled]="saving()">Save note</button>
      </mat-dialog-actions>
    </form>
  `,
  styles: `
    fieldset { display: flex; flex-wrap: wrap; gap: .5rem; border: 0; margin: 0 0 1rem; padding: 0; }
    legend { padding: 0; margin-bottom: .4rem; font-weight: 600; }
    label { position: relative; cursor: pointer; }
    label input { position: absolute; inset: 0; width: 100%; height: 100%; margin: 0; opacity: 0; cursor: pointer; }
    label span { display: block; padding: .4rem .85rem; border-radius: 99px; font-weight: 600; font-size: .9375rem; background: var(--note-tint); color: var(--note); border: 2px solid transparent; }
    label input:checked + span { border-color: var(--note); }
    label input:focus-visible + span { outline: 2px solid var(--ink); outline-offset: 2px; }
  `,
})
export class NoteDialog extends FormDialog {
  private readonly api = inject(ApiService);
  protected readonly data = inject<NoteDialogData>(MAT_DIALOG_DATA);
  protected readonly colors: { value: NoteColor; name: string }[] = [
    { value: 'BLUE', name: 'Blue' }, { value: 'PURPLE', name: 'Purple' }, { value: 'PINK', name: 'Pink' },
    { value: 'GREEN', name: 'Green' }, { value: 'GREY', name: 'Grey' },
  ];

  protected readonly form = inject(NonNullableFormBuilder).group({
    title: [this.data.note?.title ?? '', [requiredText, Validators.maxLength(120)]],
    date: [this.data.note?.date ?? this.data.date, Validators.required],
    time: [this.data.note?.time?.slice(0, 5) ?? ''],
    details: [this.data.note?.details ?? '', Validators.maxLength(1000)],
    color: [this.data.note?.color ?? ('BLUE' as NoteColor)],
  });

  protected request() {
    const value = this.form.getRawValue();
    return this.api.notes.save(this.data.note?.id, { ...value, time: value.time || null });
  }
}
