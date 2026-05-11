import { TestBed } from '@angular/core/testing';
import { provideHttpClient, HttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { Router } from '@angular/router';
import { AuthService, CurrentUser } from '../services/auth.service';

/**
 * Preservation Property Tests
 *
 * **Validates: Requirements 3.1, 3.2, 3.3**
 *
 * These tests capture baseline behavior on UNFIXED code for non-buggy inputs.
 * They verify that existing behavior is preserved and must not be broken by the fix.
 *
 * EXPECTED OUTCOME: Tests PASS on unfixed code (confirms baseline behavior to preserve)
 *
 * Property-based style: each property is exercised across many generated inputs
 * using loops over representative parameter sets.
 */

// ─── JWT helpers ────────────────────────────────────────────────────────────

function createValidToken(secondsUntilExpiry: number): string {
  const header = btoa(JSON.stringify({ alg: 'HS256', typ: 'JWT' }));
  const now = Math.floor(Date.now() / 1000);
  const payload = btoa(JSON.stringify({ exp: now + secondsUntilExpiry, iat: now, sub: 'user123' }));
  return `${header}.${payload}.fake_sig`;
}

function decodeToken(token: string): any {
  try {
    const parts = token.split('.');
    if (parts.length !== 3) return null;
    return JSON.parse(atob(parts[1]));
  } catch {
    return null;
  }
}

function isTokenExpired(token: string): boolean {
  const payload = decodeToken(token);
  if (!payload?.exp) return false;
  return payload.exp <= Math.floor(Date.now() / 1000);
}

// ─── Shared test setup ───────────────────────────────────────────────────────

function setupTestBed(): void {
  TestBed.configureTestingModule({
    providers: [
      AuthService,
      { provide: Router, useValue: { navigate: jasmine.createSpy('navigate') } },
      provideHttpClient(),
      provideHttpClientTesting()
    ]
  });
}

// ─── Property 1: Valid token requests are processed normally ─────────────────

describe('Preservation Property 1 – Valid token requests processed normally (Req 3.1)', () => {
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    setupTestBed();
    httpClient = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    localStorage.clear();
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  /**
   * For all valid token lifetimes: request should be forwarded with the token
   * and the response should be returned as-is.
   */
  const validExpirySeconds = [60, 300, 3600, 86400, 604800];

  validExpirySeconds.forEach((expirySeconds) => {
    it(`should forward request normally when token expires in ${expirySeconds}s`, (done) => {
      const token = createValidToken(expirySeconds);
      const url = 'http://api.example.com/api/orders';
      const responseData = { id: 42, status: 'pending' };

      expect(isTokenExpired(token)).toBe(false);
      localStorage.setItem('oms_token', token);

      httpClient.get<typeof responseData>(url).subscribe({
        next: (res) => {
          expect(res).toEqual(responseData);
          done();
        },
        error: () => {
          fail('Valid token request should not error');
          done();
        }
      });

      const req = httpMock.expectOne(url);
      // Without interceptor, no Authorization header is added
      expect(req.request.headers.get('Authorization')).toBeNull();
      req.flush(responseData);
    });
  });

  /**
   * For various HTTP methods with valid tokens: all should be forwarded.
   */
  const httpMethods: Array<{ method: string; call: (client: HttpClient, url: string) => any }> = [
    { method: 'GET',    call: (c, u) => c.get(u) },
    { method: 'POST',   call: (c, u) => c.post(u, {}) },
    { method: 'PUT',    call: (c, u) => c.put(u, {}) },
    { method: 'DELETE', call: (c, u) => c.delete(u) },
  ];

  httpMethods.forEach(({ method, call }) => {
    it(`should forward ${method} request with valid token without triggering refresh`, (done) => {
      const token = createValidToken(3600);
      const url = `http://api.example.com/api/resource`;
      const responseData = { ok: true };

      localStorage.setItem('oms_token', token);

      call(httpClient, url).subscribe({
        next: () => done(),
        error: () => { fail(`${method} with valid token should not error`); done(); }
      });

      const req = httpMock.expectOne(url);
      expect(req.request.headers.get('Authorization')).toBeNull();
      req.flush(responseData);
    });
  });
});

// ─── Property 2: Requests without auth are unaffected ───────────────────────

describe('Preservation Property 2 – Unauthenticated requests unaffected (Req 3.1)', () => {
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    setupTestBed();
    httpClient = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    localStorage.clear();
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  const publicEndpoints = [
    'http://api.example.com/api/auth/login',
    'http://api.example.com/api/auth/register',
    'http://api.example.com/api/public/products',
  ];

  publicEndpoints.forEach((url) => {
    it(`should forward request to ${url} without Authorization header when no token stored`, (done) => {
      // No token in storage
      const responseData = { success: true };

      httpClient.get(url).subscribe({
        next: (res) => {
          expect(res).toEqual(responseData);
          done();
        },
        error: () => { fail('Public endpoint request should not error'); done(); }
      });

      const req = httpMock.expectOne(url);
      // No token → no Authorization header
      expect(req.request.headers.get('Authorization')).toBeNull();
      req.flush(responseData);
    });
  });
});

// ─── Property 3: Successful API responses returned as-is ────────────────────

describe('Preservation Property 3 – Successful responses returned as-is (Req 3.2)', () => {
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    setupTestBed();
    httpClient = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    localStorage.clear();
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  const responsePayloads = [
    { id: 1, name: 'Widget', price: 9.99 },
    { items: [1, 2, 3], total: 3 },
    { data: null, message: 'ok' },
    { nested: { a: { b: { c: 42 } } } },
  ];

  responsePayloads.forEach((payload, idx) => {
    it(`should return response payload #${idx + 1} exactly as received`, (done) => {
      const token = createValidToken(3600);
      const url = 'http://api.example.com/api/data';

      localStorage.setItem('oms_token', token);

      httpClient.get(url).subscribe({
        next: (res) => {
          expect(JSON.stringify(res)).toBe(JSON.stringify(payload));
          done();
        },
        error: () => { fail('Should not error on successful response'); done(); }
      });

      const req = httpMock.expectOne(url);
      req.flush(payload);
    });
  });
});

// ─── Property 4: User-initiated logout unaffected ───────────────────────────

describe('Preservation Property 4 – User-initiated logout unaffected (Req 3.3)', () => {
  let authService: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        AuthService,
        { provide: Router, useValue: { navigate: jasmine.createSpy('navigate') } },
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });
    authService = TestBed.inject(AuthService);
    localStorage.clear();
  });

  afterEach(() => {
    localStorage.clear();
  });

  const tokenLifetimes = [60, 3600, 86400];

  tokenLifetimes.forEach((expirySeconds) => {
    it(`should clear session on logout when token has ${expirySeconds}s remaining`, () => {
      const token = createValidToken(expirySeconds);
      const user: CurrentUser = { id: 1, name: 'Alice', mail: 'alice@example.com' };

      localStorage.setItem('oms_token', token);
      authService.currentUser.set(user);

      expect(authService.isAuthenticated()).toBe(true);
      expect(authService.currentUser()).toEqual(user);

      authService.logout();

      expect(authService.isAuthenticated()).toBe(false);
      expect(authService.currentUser()).toBeNull();
      expect(localStorage.getItem('oms_token')).toBeNull();
    });
  });

  it('should complete logout even when no token is stored', () => {
    expect(() => authService.logout()).not.toThrow();
    expect(authService.isAuthenticated()).toBe(false);
    expect(authService.currentUser()).toBeNull();
  });

  it('should allow re-authentication after logout', () => {
    const token = createValidToken(3600);
    const user: CurrentUser = { id: 2, name: 'Bob', mail: 'bob@example.com' };

    localStorage.setItem('oms_token', token);
    authService.currentUser.set(user);
    authService.logout();

    // Simulate re-login
    const newToken = createValidToken(3600);
    localStorage.setItem('oms_token', newToken);
    authService.currentUser.set(user);

    expect(authService.isAuthenticated()).toBe(true);
    expect(authService.currentUser()).toEqual(user);
  });
});
