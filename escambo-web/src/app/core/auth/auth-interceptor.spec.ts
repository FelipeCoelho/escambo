import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { API_BASE_URL } from '../api/api-config';
import { authInterceptor } from './auth-interceptor';
import { AuthService } from './auth-service';
import { sessionStore } from './session-storage';

describe('authInterceptor', () => {
  let http: HttpClient;
  let backend: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();
    sessionStore.write({
      session: {
        accessToken: 'jwt',
        tokenType: 'Bearer',
        expiresIn: 3600,
        member: { id: 'm1', email: 'm@x.local', name: 'M', phone: null, neighborhood: 'C', skills: [], role: 'MEMBER' },
      },
      expiresAt: Date.now() + 60_000,
    });
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: '**', children: [] }]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        { provide: API_BASE_URL, useValue: 'http://localhost:8080/api/v1' },
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
  });

  afterEach(() => backend.verify());

  it('sends the token only to the Escambo API', () => {
    http.get('http://localhost:8080/api/v1/wallet').subscribe();
    http.get('https://cdn.example.com/x.json').subscribe();

    expect(backend.expectOne('http://localhost:8080/api/v1/wallet').request.headers.get('Authorization')).toBe('Bearer jwt');
    expect(backend.expectOne('https://cdn.example.com/x.json').request.headers.has('Authorization')).toBe(false);
  });

  it('logs out on 401', () => {
    http.get('http://localhost:8080/api/v1/me').subscribe({ error: () => undefined });
    backend.expectOne('http://localhost:8080/api/v1/me').flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(TestBed.inject(AuthService).isAuthenticated()).toBe(false);
  });
});
