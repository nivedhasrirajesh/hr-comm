import { Announcement, CompanyEvent, HolidayType, ResignationStatus, RoleName } from '../core/models';

export type Tone = 'good' | 'warn' | 'bad' | 'info' | 'neutral';
export interface StatusLabel { text: string; tone: Tone; }

export const ROLE_LABELS: Record<RoleName, string> = {
  EMPLOYEE: 'Employee',
  MANAGER: 'Manager',
  HR_ADMIN: 'HR administrator',
};

export const HOLIDAY_TYPES: Record<HolidayType, StatusLabel> = {
  PUBLIC: { text: 'Public', tone: 'info' },
  OPTIONAL: { text: 'Optional', tone: 'warn' },
};

export const EVENT_STATUS: Record<CompanyEvent['status'], StatusLabel> = {
  UPCOMING: { text: 'Upcoming', tone: 'info' },
  ONGOING: { text: 'Happening now', tone: 'good' },
  COMPLETED: { text: 'Finished', tone: 'neutral' },
};

export const ANNOUNCEMENT_STATUS: Record<Announcement['status'], StatusLabel> = {
  SCHEDULED: { text: 'Scheduled', tone: 'warn' },
  ACTIVE: { text: 'Active', tone: 'good' },
  EXPIRED: { text: 'Expired', tone: 'neutral' },
};

export const RESIGNATION_STATUS: Record<ResignationStatus, StatusLabel> = {
  PENDING_MANAGER: { text: 'Manager review', tone: 'warn' },
  PENDING_HR: { text: 'HR review', tone: 'warn' },
  APPROVED: { text: 'Approved', tone: 'good' },
  REJECTED: { text: 'Rejected', tone: 'bad' },
};
