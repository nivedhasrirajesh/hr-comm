import { Routes } from '@angular/router';
import { authGuard, guestGuard, roleGuard } from './core/guards';

export const routes: Routes = [
  {
    path: 'login',
    title: 'Sign in',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/login.page').then((m) => m.LoginPage),
  },
  {
    path: 'forgot-password',
    title: 'Forgot password',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/forgot-password.page').then((m) => m.ForgotPasswordPage),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./core/shell').then((m) => m.Shell),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      {
        path: 'dashboard',
        title: 'Dashboard',
        loadComponent: () => import('./features/dashboard/dashboard.page').then((m) => m.DashboardPage),
      },
      {
        path: 'calendar',
        title: 'Calendar',
        loadComponent: () => import('./features/calendar/calendar.page').then((m) => m.CalendarPage),
      },
      { path: 'holidays', redirectTo: 'calendar' },
      {
        path: 'events',
        title: 'Events',
        loadComponent: () => import('./features/events/events.page').then((m) => m.EventsPage),
      },
      {
        path: 'announcements',
        title: 'Announcements',
        loadComponent: () => import('./features/announcements/announcements.page').then((m) => m.AnnouncementsPage),
      },
      {
        path: 'resignation',
        title: 'Resignation',
        loadComponent: () => import('./features/resignation/resignation.page').then((m) => m.ResignationPage),
      },
      {
        path: 'assistant',
        title: 'AI assistant',
        loadComponent: () => import('./features/ai-chat/assistant.page').then((m) => m.AssistantPage),
      },
      {
        path: 'admin/employees',
        title: 'Employees',
        canActivate: [roleGuard('HR_ADMIN')],
        loadComponent: () => import('./features/admin/employees.page').then((m) => m.EmployeesPage),
      },
      {
        path: 'admin/thoughts',
        title: 'Daily thoughts',
        canActivate: [roleGuard('HR_ADMIN')],
        loadComponent: () => import('./features/admin/thoughts.page').then((m) => m.ThoughtsPage),
      },
      {
        path: 'no-access',
        title: 'No access',
        data: { heading: 'You do not have access to this page', text: 'Your role does not include it. Ask the HR team if you think it should.' },
        loadComponent: () => import('./core/message.page').then((m) => m.MessagePage),
      },
      {
        path: '**',
        title: 'Page not found',
        data: { heading: 'This page does not exist', text: 'The address may be mistyped, or the page has moved.' },
        loadComponent: () => import('./core/message.page').then((m) => m.MessagePage),
      },
    ],
  },
];
