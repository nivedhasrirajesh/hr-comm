import { DatePipe } from '@angular/common';
import { Component, computed, inject, input, linkedSignal, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIcon } from '@angular/material/icon';
import { MatInput } from '@angular/material/input';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { todayIso } from '../../core/dates';
import { createLoader } from '../../core/loader';
import { CalendarNote, Holiday } from '../../core/models';
import { ToastService } from '../../core/toast.service';
import { ConfirmService } from '../../shared/confirm.dialog';
import { DateBlock } from '../../shared/date-block';
import { ItemActions } from '../../shared/item-actions';
import { HOLIDAY_TYPES } from '../../shared/labels';
import { PageHeader } from '../../shared/page-header';
import { StateView } from '../../shared/state-view';
import { StatusChip } from '../../shared/status-chip';
import { groupByDay } from './calendar-entries';
import { CalendarView } from './calendar-view';
import { HolidayDialog } from './holiday.dialog';
import { NoteDialog, NoteDialogData } from './note.dialog';

/** Company holidays and events together with the private notes of the user. */
@Component({
  imports: [
    CalendarView, DateBlock, DatePipe, FormsModule, ItemActions, MatButton, MatFormFieldModule, MatIcon, MatInput,
    PageHeader, RouterLink, StateView, StatusChip,
  ],
  templateUrl: './calendar.page.html',
  styleUrl: './calendar.page.scss',
})
export class CalendarPage {
  private readonly api = inject(ApiService);
  private readonly dialog = inject(MatDialog);
  private readonly confirm = inject(ConfirmService);
  private readonly toast = inject(ToastService);

  /** Filled from the address: /calendar?date=2026-01-31 */
  readonly date = input<string>();

  protected readonly isHr = inject(AuthService).isHr;
  protected readonly loader = createLoader(() => forkJoin({
    holidays: this.api.holidays.list(), events: this.api.events.list(), notes: this.api.notes.list(),
  }));
  protected readonly types = HOLIDAY_TYPES;
  protected readonly draft = { text: 'Draft', tone: 'neutral' } as const;
  protected readonly today = todayIso();

  protected readonly selected = linkedSignal(() => {
    const date = this.date();
    return date && /^\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\d|3[01])$/.test(date) ? date : this.today;
  });
  protected readonly year = linkedSignal(() => Number(this.selected().slice(0, 4)));
  protected readonly search = signal('');

  protected readonly entries = computed(() => {
    const data = this.loader.data();
    return groupByDay(data?.holidays ?? [], data?.events ?? [], data?.notes ?? []);
  });
  protected readonly day = computed(() => this.entries().get(this.selected()) ?? { holidays: [], events: [], notes: [] });
  protected readonly dayIsEmpty = computed(() => {
    const { holidays, events, notes } = this.day();
    return holidays.length + events.length + notes.length === 0;
  });
  protected readonly filtered = computed(() => {
    const text = this.search().trim().toLowerCase();
    return (this.loader.data()?.holidays ?? []).filter((holiday) =>
      holiday.date.startsWith(`${this.year()}-`)
      && `${holiday.name} ${holiday.description ?? ''} ${this.types[holiday.type].text}`.toLowerCase().includes(text));
  });

  protected editNote(note?: CalendarNote): void {
    const data: NoteDialogData = { note, date: this.selected() };
    this.dialog.open(NoteDialog, { data, width: '520px' }).afterClosed().subscribe((saved?: CalendarNote) => {
      if (saved) {
        this.toast.success(note ? 'Note updated' : 'Note added');
        this.selected.set(saved.date);
        this.loader.reload();
      }
    });
  }

  protected removeNote(note: CalendarNote): void {
    this.confirm.delete('note', note.title, () => this.api.notes.delete(note.id), 'your calendar').subscribe(() => {
      this.toast.success('Note deleted');
      this.loader.reload();
    });
  }

  protected editHoliday(holiday?: Holiday): void {
    this.dialog.open(HolidayDialog, { data: holiday, width: '560px' }).afterClosed().subscribe((saved) => {
      if (saved) {
        this.toast.success(holiday ? 'Holiday updated' : 'Holiday added');
        this.loader.reload();
      }
    });
  }

  protected removeHoliday(holiday: Holiday): void {
    this.confirm.delete('holiday', holiday.name, () => this.api.holidays.delete(holiday.id)).subscribe(() => {
      this.toast.success('Holiday deleted');
      this.loader.reload();
    });
  }
}
