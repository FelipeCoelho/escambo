import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { API_BASE_URL } from '../api/api-config';
import { Me, ProfileRequest, RegisterRequest, Session } from '../api/models';
import { sessionStore } from './session-storage';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(API_BASE_URL);
  private readonly session = signal<Session | null>(sessionStore.read()?.session ?? null);

  readonly member = computed(() => this.session()?.member ?? null);
  readonly isAuthenticated = computed(() => this.session() !== null);
  readonly isAdmin = computed(() => this.member()?.role === 'ADMIN');

  token(): string | null {
    const stored = sessionStore.read();
    if (stored === null && this.session() !== null) {
      this.logout();
    }
    return stored?.session.accessToken ?? null;
  }

  login(email: string, password: string): Observable<Session> {
    return this.http
      .post<Session>(`${this.baseUrl}/auth/login`, { email, password })
      .pipe(tap((session) => this.start(session)));
  }

  register(request: RegisterRequest): Observable<Session> {
    return this.http
      .post<Session>(`${this.baseUrl}/auth/register`, request)
      .pipe(tap((session) => this.start(session)));
  }

  updateProfile(request: ProfileRequest): Observable<Me> {
    return this.http.put<Me>(`${this.baseUrl}/me`, request).pipe(tap((member) => this.replaceMember(member)));
  }

  logout(): void {
    sessionStore.clear();
    this.session.set(null);
  }

  private start(session: Session): void {
    sessionStore.write({ session, expiresAt: Date.now() + session.expiresIn * 1000 });
    this.session.set(session);
  }

  private replaceMember(member: Me): void {
    const current = sessionStore.read();
    if (current !== null) {
      const session = { ...current.session, member };
      sessionStore.write({ ...current, session });
      this.session.set(session);
    }
  }
}
