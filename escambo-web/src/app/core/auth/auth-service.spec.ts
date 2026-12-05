import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { API_BASE_URL } from '../api/api-config';
import { Session } from '../api/models';
import { AuthService } from './auth-service';
import { sessionStore } from './session-storage';

const SESSION: Session = {
  accessToken: 'jwt',
  tokenType: 'Bearer',
  expiresIn: 3600,
  member: { id: 'm1', email: 'maria@x.local', name: 'Maria', phone: null, neighborhood: 'Centro', skills: [], role: 'MEMBER' },
};

describe('AuthService', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), { provide: API_BASE_URL, useValue: '/api/v1' }],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('starts and clears the session', () => {
    const auth = TestBed.inject(AuthService);
    auth.login('maria@x.local', 'Senha2026forte').subscribe();
    http.expectOne('/api/v1/auth/login').flush(SESSION);

    expect(auth.isAuthenticated()).toBe(true);
    expect(auth.isAdmin()).toBe(false);
    expect(auth.token()).toBe('jwt');

    auth.logout();
    expect(auth.isAuthenticated()).toBe(false);
    expect(sessionStore.read()).toBeNull();
  });

  it('ignores expired sessions', () => {
    sessionStore.write({ session: SESSION, expiresAt: Date.now() - 1 });
    expect(TestBed.inject(AuthService).isAuthenticated()).toBe(false);
  });
});
