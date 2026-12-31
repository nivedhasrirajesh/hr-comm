import { HttpErrorResponse } from '@angular/common/http';
import { FormControl, FormGroup } from '@angular/forms';
import { buildSteps } from '../features/resignation/approval-timeline';
import { attentionOf } from '../features/admin/attention';
import { eventDays } from '../features/calendar/calendar-entries';
import { addDays, daysBetween, monthCells, todayIso } from './dates';
import { applyServerErrors, isReady, notInPast, requiredText } from './errors';
import { CompanyEvent, Resignation, User } from './models';

describe('dates', () => {
  it('adds days across months, leap days and clock changes', () => {
    expect(addDays('2028-02-28', 1)).toBe('2028-02-29');
    expect(addDays('2026-12-31', 1)).toBe('2027-01-01');
    expect(daysBetween('2026-03-01', '2026-04-01')).toBe(31);
  });

  it('starts the calendar week on Monday', () => {
    const cells = monthCells(2026, 1); // 1 February 2026 is a Sunday
    expect(cells.slice(0, 7)).toEqual([null, null, null, null, null, null, '2026-02-01']);
    expect(cells.at(-1)).toBe('2026-02-28');
  });
});

describe('calendar', () => {
  const days = (startAt: string, endAt: string) => eventDays({ startAt, endAt } as CompanyEvent);

  it('shows an event on each of its days', () => {
    expect(days('2026-01-30T10:00:00', '2026-01-30T12:00:00')).toEqual(['2026-01-30']);
    expect(days('2026-01-30T10:00:00', '2026-02-01T12:00:00')).toEqual(['2026-01-30', '2026-01-31', '2026-02-01']);
    expect(days('2026-01-30T18:00:00', '2026-01-31T00:00:00')).toEqual(['2026-01-30']);
  });
});

describe('employees who need attention', () => {
  const user = (lastWorkingDay: string | null, resetRequestedAt: string | null = null, active = true) =>
    ({ lastWorkingDay, resetRequestedAt, active }) as User;

  it('highlights password requests and last days less than a week away', () => {
    const today = '2026-12-30';
    expect(attentionOf(user('2027-01-05'), today)).toBe('leaving');
    expect(attentionOf(user('2026-12-30'), today)).toBe('leaving');
    expect(attentionOf(user('2027-01-06'), today)).toBeNull();
    expect(attentionOf(user(null), today)).toBeNull();
    expect(attentionOf(user('2027-01-01', '2026-12-29T10:00:00'), today)).toBe('password');
    expect(attentionOf(user('2027-01-01', '2026-12-29T10:00:00', false), today)).toBeNull();
  });
});

describe('form errors', () => {
  it('refuses past days but keeps the original day of an older item', () => {
    const check = notInPast('2020-01-01');
    expect(check(new FormControl('2020-01-01'))).toBeNull();
    expect(check(new FormControl('2020-01-02'))).toEqual({ past: true });
    expect(check(new FormControl(todayIso()))).toBeNull();
    expect(notInPast()(new FormControl('2020-01-01T10:00'))).toEqual({ past: true });
  });

  it('shows server errors at the field and clears them on the next try', () => {
    const form = new FormGroup({ endAt: new FormControl('x'), title: new FormControl('  ', requiredText) });
    expect(isReady(form)).toBeFalse();
    form.controls.title.setValue('Town hall');
    const error = new HttpErrorResponse({ status: 400, error: { message: 'Wrong', fieldErrors: { endAt: 'Too early' } } });
    expect(applyServerErrors(form, error)).toBe('');
    expect(form.controls.endAt.errors).toEqual({ server: 'Too early' });
    expect(isReady(form)).toBeTrue();
  });
});

describe('approval timeline', () => {
  const base: Resignation = {
    id: 1, employeeId: 4, employeeCode: 'EMP001', employeeName: 'Asha', designation: '', departmentName: '',
    managerName: 'Daniel', reason: '', resignationDate: '2026-01-01', lastWorkingDay: '2026-02-01',
    status: 'PENDING_MANAGER', submittedAt: '2026-01-01T10:00:00', canDecide: false, history: [],
  };
  const states = (change: Partial<Resignation>) => buildSteps({ ...base, ...change }).map((step) => step.state);
  const entry = (stage: 'MANAGER' | 'HR', decision: 'APPROVED' | 'REJECTED') =>
    ({ stage, decision, approverName: 'X', comments: null, decidedAt: '2026-01-02T10:00:00' });

  it('follows the request through every status', () => {
    expect(states({})).toEqual(['done', 'current', 'waiting', 'waiting']);
    expect(states({ status: 'PENDING_HR', history: [entry('MANAGER', 'APPROVED')] })).toEqual(['done', 'done', 'current', 'waiting']);
    expect(states({ status: 'REJECTED', history: [entry('MANAGER', 'REJECTED')] })).toEqual(['done', 'rejected', 'skipped', 'rejected']);
    expect(states({ status: 'APPROVED', managerName: null, history: [entry('HR', 'APPROVED')] })).toEqual(['done', 'skipped', 'done', 'done']);
  });
});
