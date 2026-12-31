/** Types that mirror the JSON of the backend. Dates are ISO text, for example "2026-01-31". */

export type RoleName = 'EMPLOYEE' | 'MANAGER' | 'HR_ADMIN';

export interface User {
  id: number;
  employeeCode: string;
  fullName: string;
  email: string;
  designation: string;
  joiningDate: string;
  role: RoleName;
  departmentId: number;
  departmentName: string;
  managerId: number | null;
  managerName: string | null;
  active: boolean;
  /** Set while HR still has to give this person a new password. */
  resetRequestedAt: string | null;
  /** The coming last working day of an approved resignation. */
  lastWorkingDay: string | null;
}

export interface UserRequest {
  employeeCode: string;
  fullName: string;
  email: string;
  designation: string;
  joiningDate: string;
  role: RoleName;
  departmentId: number | null;
  managerId: number | null;
  active: boolean;
  password: string;
}

export interface LoginResponse { token: string; user: User; }
export interface MessageResponse { message: string; }
export interface Department { id: number; name: string; }
export interface Role { name: RoleName; description: string; }

export type HolidayType = 'PUBLIC' | 'OPTIONAL';
export interface HolidayRequest {
  name: string;
  date: string;
  type: HolidayType;
  description: string | null;
  published: boolean;
}
export interface Holiday extends HolidayRequest { id: number; }

export interface EventRequest {
  title: string;
  description: string;
  venue: string;
  startAt: string;
  endAt: string;
}
export interface CompanyEvent extends EventRequest {
  id: number;
  status: 'UPCOMING' | 'ONGOING' | 'COMPLETED';
}

export interface AnnouncementRequest {
  title: string;
  content: string;
  startDate: string;
  endDate: string;
}
export interface Announcement extends AnnouncementRequest {
  id: number;
  status: 'SCHEDULED' | 'ACTIVE' | 'EXPIRED';
}

export interface ThoughtRequest { content: string; author: string | null; date: string; }
export interface Thought extends ThoughtRequest { id: number; }

export type NoteColor = 'BLUE' | 'PURPLE' | 'PINK' | 'GREEN' | 'GREY';
export interface NoteRequest {
  title: string;
  details: string | null;
  date: string;
  /** "16:00" or null for a note without a time. */
  time: string | null;
  color: NoteColor;
}
export interface CalendarNote extends NoteRequest { id: number; }

export type ResignationStatus = 'PENDING_MANAGER' | 'PENDING_HR' | 'APPROVED' | 'REJECTED';
export interface ResignationRequest { reason: string; resignationDate: string; lastWorkingDay: string; }
export interface ApprovalEntry {
  stage: 'MANAGER' | 'HR';
  decision: 'APPROVED' | 'REJECTED';
  approverName: string;
  comments: string | null;
  decidedAt: string;
}
export interface Resignation extends ResignationRequest {
  id: number;
  employeeId: number;
  employeeCode: string;
  employeeName: string;
  designation: string;
  departmentName: string;
  managerName: string | null;
  status: ResignationStatus;
  submittedAt: string;
  canDecide: boolean;
  history: ApprovalEntry[];
}

export interface Dashboard {
  holidayCount: number;
  eventCount: number;
  announcementCount: number;
  holidays: Holiday[];
  events: CompanyEvent[];
  announcements: Announcement[];
  thought: Thought | null;
  resignation: Resignation | null;
  pendingTeamRequests: number;
}

export interface ActivityItem { type: 'EVENT' | 'ANNOUNCEMENT' | 'RESIGNATION'; text: string; link: string; at: string; }
export interface HrDashboard {
  employeeCount: number;
  upcomingEventCount: number;
  pendingResignationCount: number;
  activeAnnouncementCount: number;
  resignationSummary: Record<ResignationStatus, number>;
  recentActivity: ActivityItem[];
}

export interface AppNotification {
  id: number;
  type: 'EVENT' | 'ANNOUNCEMENT' | 'RESIGNATION' | 'ACCOUNT' | 'REMINDER';
  title: string;
  message: string;
  link: string;
  read: boolean;
  createdAt: string;
}
export interface NotificationList { unreadCount: number; items: AppNotification[]; }

export interface ChatAnswer { answer: string; sources: string[]; }
export interface ChatEntry { id: number; question: string; answer: string; createdAt: string; }
