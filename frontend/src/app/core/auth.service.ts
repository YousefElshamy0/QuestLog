import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, catchError, of, tap } from 'rxjs';
import { User } from '../models/user';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly user = signal<User | null>(null);

  readonly currentUser = this.user.asReadonly();
  readonly isAdmin = computed(() => this.user()?.role === 'ADMIN');

  login(email: string, password: string): Observable<User> {
    return this.http
      .post<User>('/api/auth/login', { email, password })
      .pipe(tap(user => this.user.set(user)));
  }

  logout(): Observable<void> {
    return this.http.post<void>('/api/auth/logout', {}).pipe(tap(() => this.clear()));
  }

  /** Asks the server who is logged in (the session survives page reloads). */
  loadCurrentUser(): Observable<User | null> {
    if (this.user()) {
      return of(this.user());
    }
    return this.http.get<User>('/api/auth/me').pipe(
      tap(user => this.user.set(user)),
      catchError(() => of(null))
    );
  }

  clear(): void {
    this.user.set(null);
  }
}
