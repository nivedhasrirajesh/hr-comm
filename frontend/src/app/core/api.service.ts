import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import {
  Announcement, AnnouncementRequest, CalendarNote, ChatAnswer, ChatEntry, CompanyEvent, Dashboard, Department, EventRequest,
  Holiday, HolidayRequest, HrDashboard, MessageResponse, NoteRequest, NotificationList, Resignation, ResignationRequest, Role,
  Thought, ThoughtRequest, User, UserRequest,
} from './models';

/** Create, read, update and delete calls for one kind of content. */
class Crud<Item, Request> {
  constructor(private readonly http: HttpClient, private readonly url: string) {}

  list() { return this.http.get<Item[]>(this.url); }
  create(body: Request) { return this.http.post<Item>(this.url, body); }
  update(id: number, body: Request) { return this.http.put<Item>(`${this.url}/${id}`, body); }
  delete(id: number) { return this.http.delete<void>(`${this.url}/${id}`); }
  /** Updates when there is an id and creates otherwise. */
  save(id: number | undefined, body: Request) {
    return id === undefined ? this.create(body) : this.update(id, body);
  }
}

/** Every backend call of the app, except sign-in (see AuthService). */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  readonly holidays = new Crud<Holiday, HolidayRequest>(this.http, '/api/holidays');
  readonly events = new Crud<CompanyEvent, EventRequest>(this.http, '/api/events');
  readonly announcements = new Crud<Announcement, AnnouncementRequest>(this.http, '/api/announcements');
  readonly thoughts = new Crud<Thought, ThoughtRequest>(this.http, '/api/thoughts');
  readonly notes = new Crud<CalendarNote, NoteRequest>(this.http, '/api/calendar-notes');
  readonly users = new Crud<User, UserRequest>(this.http, '/api/users');

  roles() { return this.http.get<Role[]>('/api/roles'); }
  departments() { return this.http.get<Department[]>('/api/departments'); }

  dashboard() { return this.http.get<Dashboard>('/api/dashboard'); }
  hrDashboard() { return this.http.get<HrDashboard>('/api/dashboard/hr'); }

  /** The requests that the user may review, or with own = true those that the user submitted. */
  resignations(own: boolean) { return this.http.get<Resignation[]>('/api/resignation', { params: { own } }); }
  submitResignation(body: ResignationRequest) { return this.http.post<Resignation>('/api/resignation', body); }
  decideResignation(action: 'approve' | 'reject', resignationId: number, comments: string) {
    return this.http.put<Resignation>(`/api/resignation/${action}`, { resignationId, comments });
  }

  notifications() { return this.http.get<NotificationList>('/api/notifications'); }
  markNotificationRead(id: number) { return this.http.put<void>(`/api/notifications/${id}/read`, null); }
  markAllNotificationsRead() { return this.http.put<void>('/api/notifications/read-all', null); }

  chatHistory() { return this.http.get<ChatEntry[]>('/api/ai/chat'); }
  askAssistant(question: string) { return this.http.post<ChatAnswer>('/api/ai/chat', { question }); }

  requestPasswordReset(identifier: string) {
    return this.http.post<MessageResponse>('/api/auth/forgot-password', { identifier });
  }
  changePassword(currentPassword: string, newPassword: string) {
    return this.http.put<MessageResponse>('/api/auth/password', { currentPassword, newPassword });
  }
}
