/** Helpers for ISO dates ("2026-01-31"). They use local time, so a date never shifts by a day. */

export function toIso(date: Date): string {
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${date.getFullYear()}-${month}-${day}`;
}

export function todayIso(): string {
  return toIso(new Date());
}

/** The current minute in the format of a date-time input, for example "2026-01-31T10:00". */
export function nowIso(): string {
  const now = new Date();
  return `${toIso(now)}T${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
}

/** The first value a date input should offer. An existing older value stays selectable. */
export function earliestOf(original: string | undefined, now: string): string {
  return original && original < now ? original : now;
}

export function addDays(iso: string, days: number): string {
  const [year, month, day] = iso.split('-').map(Number);
  return toIso(new Date(year, month - 1, day + days));
}

/** Whole days from one ISO date to another. */
export function daysBetween(from: string, to: string): number {
  const utc = (iso: string) => {
    const [year, month, day] = iso.split('-').map(Number);
    return Date.UTC(year, month - 1, day);
  };
  return Math.round((utc(to) - utc(from)) / 86_400_000);
}

/** The cells of a month that starts on Monday. null marks an empty cell before day 1. */
export function monthCells(year: number, month: number): (string | null)[] {
  const emptyCells = (new Date(year, month, 1).getDay() + 6) % 7;
  const days = new Date(year, month + 1, 0).getDate();
  return [
    ...Array<null>(emptyCells).fill(null),
    ...Array.from({ length: days }, (_, i) => toIso(new Date(year, month, i + 1))),
  ];
}
