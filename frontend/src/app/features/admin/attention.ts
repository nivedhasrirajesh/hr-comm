import { daysBetween } from '../../core/dates';
import { User } from '../../core/models';

/** Why HR should look at an employee. A password request is more urgent than a coming last day. */
export type Attention = 'password' | 'leaving' | null;

const LEAVING_SOON_DAYS = 7;

export function isLeavingSoon(user: User, today: string): boolean {
  if (!user.active || !user.lastWorkingDay) return false;
  const days = daysBetween(today, user.lastWorkingDay);
  return days >= 0 && days < LEAVING_SOON_DAYS;
}

export function attentionOf(user: User, today: string): Attention {
  if (user.active && user.resetRequestedAt) return 'password';
  return isLeavingSoon(user, today) ? 'leaving' : null;
}

/** Puts the people who need attention first and keeps the order of the others. */
export function byAttention(today: string): (a: User, b: User) => number {
  const rank = (user: User) => ({ password: 0, leaving: 1, none: 2 })[attentionOf(user, today) ?? 'none'];
  return (a, b) => rank(a) - rank(b);
}
