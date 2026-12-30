import { DatePipe } from '@angular/common';
import { Component, computed, input, linkedSignal, model, signal } from '@angular/core';
import { MatIconButton } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatIcon } from '@angular/material/icon';
import { monthCells, todayIso } from '../../core/dates';
import { DayEntries } from './calendar-entries';

interface Chip { text: string; style: string; }
interface Cell { date: string; number: number; chips: Chip[]; hidden: number; label: string; holiday: '' | 'public' | 'optional'; }

const MAX_CHIPS = 2;

/** A calendar with a month view and a year view. Every day can be selected. */
@Component({
  selector: 'app-calendar-view',
  imports: [DatePipe, MatButtonToggleModule, MatIcon, MatIconButton],
  templateUrl: './calendar-view.html',
  styleUrl: './calendar-view.scss',
})
export class CalendarView {
  readonly entries = input.required<Map<string, DayEntries>>();
  readonly year = model.required<number>();
  readonly selected = model.required<string>();

  protected readonly view = signal<'month' | 'year'>('month');
  protected readonly month = linkedSignal(() => Number(this.selected().slice(5, 7)) - 1);
  protected readonly today = todayIso();
  protected readonly weekdays = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];

  protected readonly monthStart = computed(() => new Date(this.year(), this.month(), 1));
  protected readonly cells = computed(() => this.buildCells(this.month()));
  protected readonly months = computed(() =>
    Array.from({ length: 12 }, (_, month) => ({
      month, start: new Date(this.year(), month, 1), cells: this.buildCells(month),
    })));

  private buildCells(month: number): (Cell | null)[] {
    return monthCells(this.year(), month).map((date) => {
      if (date === null) return null;
      const day = this.entries().get(date);
      const all: Chip[] = [
        ...(day?.holidays ?? []).map((item) => ({ text: item.name, style: item.type === 'OPTIONAL' ? 'optional' : 'public' })),
        ...(day?.events ?? []).map((item) => ({ text: item.title, style: 'event' })),
        ...(day?.notes ?? []).map((item) => ({ text: item.title, style: `note note-${item.color}` })),
      ];
      const shown = all.length > MAX_CHIPS + 1 ? MAX_CHIPS : all.length;
      const first = day?.holidays[0];
      return {
        date, number: Number(date.slice(8)), chips: all.slice(0, shown), hidden: all.length - shown,
        label: all.map((chip) => chip.text).join(', '),
        holiday: !first ? '' : first.type === 'OPTIONAL' ? 'optional' : 'public',
      };
    });
  }

  /** Moves one month or one year, depending on the view. */
  protected move(step: number): void {
    if (this.view() === 'year') {
      this.year.update((year) => year + step);
      return;
    }
    const target = new Date(this.year(), this.month() + step, 1);
    this.year.set(target.getFullYear());
    this.month.set(target.getMonth());
  }

  protected goToToday(): void {
    const now = new Date();
    this.selected.set(this.today);
    this.year.set(now.getFullYear());
    this.month.set(now.getMonth());
  }

  protected openMonth(month: number): void {
    this.month.set(month);
    this.view.set('month');
  }
}
