import { addDays } from '../../core/dates';
import { CalendarNote, CompanyEvent, Holiday } from '../../core/models';

/** Everything that belongs to one day of the calendar. */
export interface DayEntries { holidays: Holiday[]; events: CompanyEvent[]; notes: CalendarNote[]; }

/** The days on which an event takes place. An event that ends at midnight does not touch the next day. */
export function eventDays(event: CompanyEvent): string[] {
  const first = event.startAt.slice(0, 10);
  let last = event.endAt.slice(0, 10);
  if (last > first && event.endAt.slice(11, 16) === '00:00') {
    last = addDays(last, -1);
  }
  const days = [first];
  while (days[days.length - 1] < last && days.length < 366) {
    days.push(addDays(days[days.length - 1], 1));
  }
  return days;
}

/** Sorts holidays, events and notes into days. Days without entries are missing. */
export function groupByDay(holidays: Holiday[], events: CompanyEvent[], notes: CalendarNote[]): Map<string, DayEntries> {
  const days = new Map<string, DayEntries>();
  const day = (date: string) => {
    const entry = days.get(date) ?? { holidays: [], events: [], notes: [] };
    days.set(date, entry);
    return entry;
  };
  holidays.forEach((holiday) => day(holiday.date).holidays.push(holiday));
  events.forEach((event) => eventDays(event).forEach((date) => day(date).events.push(event)));
  notes.forEach((note) => day(note.date).notes.push(note));
  return days;
}
