import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { Router } from '@angular/router';
import { Observable, catchError, map, of, tap } from 'rxjs';
import { LoginResponse, User } from './models';

const TOKEN_KEY = 'hr-token';

/** Knows who is signed in. The token lives in sessionStorage, so closing the tab signs the user out. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly dialog = inject(MatDialog);
  private readonly currentUser = signal<User | null>(null);

  readonly user = this.currentUser.asReadonly();
  readonly role = computed(() => this.currentUser()?.role ?? null);
  readonly isHr = computed(() => this.role() === 'HR_ADMIN');

  get token(): string | null {
    return sessionStorage.getItem(TOKEN_KEY);
  }

  login(identifier: string, password: string): Observable<User> {
    return this.http.post<LoginResponse>('/api/auth/login', { identifier, password }).pipe(
      tap((response) => {
        sessionStorage.setItem(TOKEN_KEY, response.token);
        this.currentUser.set(response.user);
      }),
      map((response) => response.user),
    );
  }

  /** Runs before the first page opens and loads the user of a saved token. */
  restore(): Observable<unknown> {
    if (!this.token) {
      return of(null);
    }
    return this.http.get<User>('/api/auth/me').pipe(
      tap((user) => this.currentUser.set(user)),
      catchError((error: HttpErrorResponse) => {
        // Keep the token when the server is only unreachable, so a reload can try again.
        if (error.status === 401) {
          sessionStorage.removeItem(TOKEN_KEY);
        }
        return of(null);
      }),
    );
  }

  logout(returnUrl?: string): void {
    sessionStorage.removeItem(TOKEN_KEY);
    this.currentUser.set(null);
    this.dialog.closeAll();
    void this.router.navigate(['/login'], { queryParams: returnUrl ? { returnUrl } : {} });
  }
}
