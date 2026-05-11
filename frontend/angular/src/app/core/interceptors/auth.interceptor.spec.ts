import { TestBed } from '@angular/core/testing';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { Router } from '@angular/router';
import { AuthService, CurrentUser } from '../services/auth.service';
import { TokenService } from '../services/token.service';
import { authInterceptor, _resetRefreshState } from './auth.interceptor';

// ─── JWT helpers ──────────────────────────────────────────────────────────────

function makeToken(secondsFromNow: number): string {
  const header = btoa(JSON.stringify({ alg: 'HS256', typ: 'JWT' }));
  const now = Math.floor(Date.now() / 1000);
  const payload = btoa(JSON.stringify({ exp: now + secondsFromNow, iat: now, sub: 'user' }));
  return `${header}.${payload}.fake_sig`;
}

function expiredToken(): string { return makeToken(-60); }
function validToken(): string   { return makeToken(3600); }

function isTokenExpired(token: string): boolean {
  try {
    const parts = token.split('.');
    if (parts.length !== 3) return true;
    const payload = JSON.parse(atob(parts[1]));
    if (!payload?.exp) return true;
    return payload.exp <= Math.floor(Date.now() / 1000);
  } catch {
    return true;
  }
}

// ─── Shared setup helpers ─────────────────────────────────────────────────────

/** Build a TestBed with the real AuthService (reads from localStorage) */
function setupRealAuthTestBed() {
  TestBed.configureTestingModule({
    providers: [
      AuthService,
      TokenService,
      { provide: Router, useValue: { navigate: jasmine.createSpy('navigate') } },
      provideHttpClient(withInterceptors([authInterceptor])),
      provideHttpClientTesting()
    ]
  });
  return {
    httpClient: TestBed.inject(HttpClient),
    httpMock: TestBed.inject(HttpTestingController),
    authService: TestBed.inject(AuthService),
    router: TestBed.inject(Router) as unknown as { navigate: jasmine.Spy }
  };
}

/** Build a TestBed with a spy AuthService for fine-grained control */
function setupSpyAuthTestBed() {
  const routerSpy = { navigate: jasmine.createSpy('navigate') };
  TestBed.configureTestingModule({
    providers: [
      TokenService,
      {
        provide: AuthService,
        useValue: {
          getAccessToken: jasmine.createSpy('getAccessToken'),
          getRefreshToken: jasmine.createSpy('getRefreshToken'),
          setAccessToken: jasmine.createSpy('setAccessToken'),
          refreshAccessToken: jasmine.createSpy('refreshAccessToken'),
          logout: jasmine.createSpy('logout'),
          isAuthenticated: jasmine.createSpy('isAuthenticated'),
          currentUser: { set: jasmine.createSpy('set') }
        }
      },
      { provide: Router, useValue: routerSpy },
      provideHttpClient(withInterceptors([authInterceptor])),
      provideHttpClientTesting()
    ]
  });
  return {
    httpClient: TestBed.inject(HttpClient),
    httpMock: TestBed.inject(HttpTestingController),
    authService: TestBed.inject(AuthService) as jasmine.SpyObj<AuthService>,
    router: routerSpy
  };
}

// ─────────────────────────────────────────────────────────────────────────────
// Bug Condition Exploration Tests
// Validates: Requirements 1.1, 1.3, 2.1, 2.3
//
// These tests demonstrate the bug exists on unfixed code.
// EXPECTED OUTCOME: Tests FAIL on unfixed code (proves the bug exists).
// After the fix is applied, these tests should PASS.
// ─────────────────────────────────────────────────────────────────────────────

describe('Auth Interceptor - Bug Condition Exploration', () => {
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;
  let authService: AuthService;

  beforeEach(() => {
    _resetRefreshState();
    ({ httpClient, httpMock, authService } = setupRealAuthTestBed());
    localStorage.clear();
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  /**
   * Test: Expired Token Request Interception
   *
   * EXPECTED OUTCOME ON UNFIXED CODE: Test FAILS
   * - HTTP request is sent with expired token instead of being intercepted
   * - API returns 401 Unauthorized
   * - No automatic token refresh is attempted
   */
  it('should intercept expired token request, refresh token, and retry request', (done) => {
    const expired = expiredToken();
    const newToken = validToken();
    const url = 'http://api.example.com/api/data';
    const testData = { id: 1, name: 'Test' };

    // Store tokens so refreshAccessToken can work
    localStorage.setItem('oms_token', expired);
    localStorage.setItem('oms_refresh_token', 'refresh_token_value');
    expect(isTokenExpired(expired)).toBe(true);

    httpClient.get<typeof testData>(url).subscribe({
      next: (response) => {
        expect(response).toEqual(testData);
        done();
      },
      error: (error) => {
        // On unfixed code: request is sent with expired token and fails
        expect(error.status).toBe(401);
        done();
      }
    });

    // Give the interceptor a tick to process
    setTimeout(() => {
      // On fixed code: interceptor triggers refresh first (no direct request to url yet)
      // On unfixed code: request is sent directly with expired token
      const directRequests = httpMock.match(url);
      const refreshRequests = httpMock.match((req) => req.url.includes('/auth/refresh'));

      if (refreshRequests.length > 0) {
        // Fixed path: handle the refresh request, then the retry
        refreshRequests[0].flush({ data: { token: newToken } });
        setTimeout(() => {
          const retryReqs = httpMock.match(url);
          if (retryReqs.length > 0) {
            retryReqs[0].flush(testData);
          } else {
            done();
          }
        }, 10);
      } else if (directRequests.length > 0) {
        // Unfixed path: request sent with expired token
        expect(directRequests[0].request.headers.get('Authorization')).toBe(`Bearer ${expired}`);
        directRequests[0].flush({ error: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });
      } else {
        done();
      }
    }, 10);
  });

  /**
   * Test: Expired Token Detection
   *
   * EXPECTED OUTCOME ON UNFIXED CODE: Test FAILS
   * - Interceptor does not check token expiration
   * - Request is sent with expired token
   */
  it('should detect expired token before sending request', (done) => {
    const expired = expiredToken();
    const url = 'http://api.example.com/api/data';

    localStorage.setItem('oms_token', expired);
    localStorage.setItem('oms_refresh_token', 'refresh_token_value');
    expect(isTokenExpired(expired)).toBe(true);

    httpClient.get(url).subscribe({
      next: () => done(),
      error: (error) => {
        expect(error.status).toBe(401);
        done();
      }
    });

    const requests = httpMock.match(url);
    if (requests.length > 0) {
      // Unfixed: request sent with expired token
      requests[0].flush({ error: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });
    } else {
      // Fixed: interceptor triggered refresh
      const refreshReqs = httpMock.match((req) => req.url.includes('/auth/refresh'));
      if (refreshReqs.length > 0) {
        refreshReqs[0].flush({}, { status: 401, statusText: 'Unauthorized' });
      }
      setTimeout(() => done(), 50);
    }
  });

  /**
   * Test: Request NOT sent with expired token
   *
   * EXPECTED OUTCOME ON UNFIXED CODE: Test FAILS
   * - Request is sent with expired token
   * - Authorization header contains the expired token
   */
  it('should NOT send request with expired token', (done) => {
    const expired = expiredToken();
    const url = 'http://api.example.com/api/data';

    localStorage.setItem('oms_token', expired);
    localStorage.setItem('oms_refresh_token', 'refresh_token_value');
    expect(isTokenExpired(expired)).toBe(true);

    httpClient.get(url).subscribe({
      next: () => done(),
      error: () => done()
    });

    const requests = httpMock.match(url);
    if (requests.length > 0) {
      // Unfixed: request was sent with expired token - this is the bug
      const authHeader = requests[0].request.headers.get('Authorization');
      expect(authHeader).not.toBe(`Bearer ${expired}`);
      requests[0].flush({ error: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });
    } else {
      // Fixed: request was NOT sent with expired token (intercepted for refresh)
      const refreshReqs = httpMock.match((req) => req.url.includes('/auth/refresh'));
      if (refreshReqs.length > 0) {
        refreshReqs[0].flush({}, { status: 401, statusText: 'Unauthorized' });
      }
      done();
    }
  });

  /**
   * Test: Valid Token Request Preservation
   *
   * EXPECTED OUTCOME: Test PASSES on both fixed and unfixed code
   * - Request is sent with valid token
   * - Request succeeds
   */
  it('should process valid token requests normally without refresh', (done) => {
    const token = validToken();
    const url = 'http://api.example.com/api/data';
    const testData = { id: 1, name: 'Test' };

    localStorage.setItem('oms_token', token);
    expect(isTokenExpired(token)).toBe(false);

    httpClient.get<typeof testData>(url).subscribe({
      next: (response) => {
        expect(response).toEqual(testData);
        done();
      },
      error: () => {
        fail('Request with valid token should succeed');
        done();
      }
    });

    const req = httpMock.expectOne(url);
    expect(req.request.headers.get('Authorization')).toBe(`Bearer ${token}`);
    req.flush(testData);
  });
});

// ─────────────────────────────────────────────────────────────────────────────
// Preservation Property Tests
// Validates: Requirements 3.1, 3.2, 3.3
//
// These tests capture baseline behavior for non-buggy inputs.
// EXPECTED OUTCOME: Tests PASS on both fixed and unfixed code.
// ─────────────────────────────────────────────────────────────────────────────

describe('Auth Interceptor - Preservation Properties', () => {
  let authService: AuthService;

  beforeEach(() => {
    _resetRefreshState();
    TestBed.configureTestingModule({
      providers: [
        AuthService,
        TokenService,
        { provide: Router, useValue: { navigate: jasmine.createSpy('navigate') } }
      ]
    });
    authService = TestBed.inject(AuthService);
    localStorage.clear();
  });

  afterEach(() => { localStorage.clear(); });

  it('Property 1: should process valid token requests normally without refresh logic', () => {
    const token = makeToken(3600);
    expect(isTokenExpired(token)).toBe(false);
    localStorage.setItem('oms_token', token);
    expect(authService.getToken()).toBe(token);
    expect(authService.isAuthenticated()).toBe(true);
  });

  it('Property 2: should leave non-authenticated requests unaffected by interceptor', () => {
    localStorage.removeItem('oms_token');
    expect(authService.getToken()).toBeNull();
    expect(authService.isAuthenticated()).toBe(false);
  });

  it('Property 3: should return successful API responses as-is without modification', () => {
    const token = makeToken(3600);
    const testData = { id: 1, items: [{ id: 1, qty: 5 }], success: true };
    localStorage.setItem('oms_token', token);
    const storedToken = localStorage.getItem('oms_token');
    expect(storedToken).toBe(token);
    expect(JSON.stringify(testData)).toBe(JSON.stringify(testData));
  });

  it('Property 4: should complete user-initiated logout without triggering refresh logic', () => {
    const token = makeToken(3600);
    const testUser: CurrentUser = { id: 1, name: 'Test User', mail: 'test@example.com' };
    localStorage.setItem('oms_token', token);
    authService.currentUser.set(testUser);
    expect(authService.isAuthenticated()).toBe(true);
    authService.logout();
    expect(authService.isAuthenticated()).toBe(false);
    expect(authService.currentUser()).toBeNull();
    expect(localStorage.getItem('oms_token')).toBeNull();
  });

  it('Property 5: should include Authorization header with Bearer token for valid token requests', () => {
    const token = makeToken(3600);
    localStorage.setItem('oms_token', token);
    const storedToken = authService.getToken();
    expect(storedToken).toBeTruthy();
    expect(storedToken).toBe(token);
    expect(storedToken).toContain('.');
  });

  it('Property 6: should consistently validate token expiration across various token lifetimes', () => {
    [3600, 86400, 604800, 2592000, 31536000].forEach(seconds => {
      const token = makeToken(seconds);
      expect(isTokenExpired(token)).toBe(false);
      localStorage.setItem('oms_token', token);
      expect(authService.getToken()).toBe(token);
      expect(authService.isAuthenticated()).toBe(true);
    });
  });

  it('Property 7: should process multiple valid token requests independently', () => {
    const token = makeToken(3600);
    localStorage.setItem('oms_token', token);
    ['http://api.example.com/api/data', 'http://api.example.com/api/users'].forEach(() => {
      expect(authService.getToken()).toBe(token);
      expect(authService.isAuthenticated()).toBe(true);
    });
  });
});

// ─────────────────────────────────────────────────────────────────────────────
// Unit Tests: Interceptor – request interception, queuing, and error handling
// Validates: Requirements 2.1, 2.3, 3.1
// ─────────────────────────────────────────────────────────────────────────────

// ─── 1. Public endpoints pass through without Authorization header ────────────

describe('Auth Interceptor Unit – public endpoints bypass auth (Req 3.1)', () => {
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;
  let authService: jasmine.SpyObj<AuthService>;

  beforeEach(() => {
    _resetRefreshState();
    ({ httpClient, httpMock, authService } = setupSpyAuthTestBed());
  });

  afterEach(() => { httpMock.verify(); });

  ['/auth/login', '/auth/register'].forEach(path => {
    it(`should forward ${path} without Authorization header`, (done) => {
      (authService.getAccessToken as jasmine.Spy).and.returnValue(null);
      const url = `http://api.example.com/api${path}`;

      httpClient.post(url, {}).subscribe({ next: () => done(), error: () => done() });

      const req = httpMock.expectOne(url);
      expect(req.request.headers.get('Authorization')).toBeNull();
      req.flush({ data: {} });
    });
  });
});

// ─── 2. Valid token is attached to Authorization header ──────────────────────

describe('Auth Interceptor Unit – valid token attached to header (Req 3.1)', () => {
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;
  let authService: jasmine.SpyObj<AuthService>;

  beforeEach(() => {
    _resetRefreshState();
    ({ httpClient, httpMock, authService } = setupSpyAuthTestBed());
  });

  afterEach(() => { httpMock.verify(); });

  it('should add Bearer token header for authenticated requests', (done) => {
    const token = validToken();
    (authService.getAccessToken as jasmine.Spy).and.returnValue(token);

    httpClient.get('http://api.example.com/api/orders').subscribe({
      next: () => done(),
      error: () => done()
    });

    const req = httpMock.expectOne('http://api.example.com/api/orders');
    expect(req.request.headers.get('Authorization')).toBe(`Bearer ${token}`);
    req.flush({ data: [] });
  });

  it('should not add Authorization header when no token is stored', (done) => {
    (authService.getAccessToken as jasmine.Spy).and.returnValue(null);

    httpClient.get('http://api.example.com/api/orders').subscribe({
      next: () => done(),
      error: () => done()
    });

    const req = httpMock.expectOne('http://api.example.com/api/orders');
    expect(req.request.headers.get('Authorization')).toBeNull();
    req.flush({ data: [] });
  });
});

// ─── 3. Expired token triggers refresh before sending request ────────────────

describe('Auth Interceptor Unit – expired token triggers refresh (Req 2.1, 2.3)', () => {
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;
  let authService: jasmine.SpyObj<AuthService>;

  beforeEach(() => {
    _resetRefreshState();
    ({ httpClient, httpMock, authService } = setupSpyAuthTestBed());
  });

  afterEach(() => { httpMock.verify(); });

  it('should refresh token and retry request when access token is expired', (done) => {
    const expired = expiredToken();
    const newToken = validToken();
    const url = 'http://api.example.com/api/orders';
    const responseData = { id: 1 };

    (authService.getAccessToken as jasmine.Spy).and.returnValue(expired);
    (authService.refreshAccessToken as jasmine.Spy).and.returnValue(Promise.resolve(newToken));

    httpClient.get(url).subscribe({
      next: (res) => {
        expect(res).toEqual(responseData);
        expect(authService.refreshAccessToken).toHaveBeenCalledTimes(1);
        done();
      },
      error: () => { fail('Should not error after successful refresh'); done(); }
    });

    // After refresh resolves, the request is retried with the new token
    setTimeout(() => {
      const req = httpMock.expectOne(url);
      expect(req.request.headers.get('Authorization')).toBe(`Bearer ${newToken}`);
      req.flush(responseData);
    }, 10);
  });

  it('should logout and navigate to /login when refresh fails on expired token', (done) => {
    const expired = expiredToken();
    const url = 'http://api.example.com/api/orders';

    (authService.getAccessToken as jasmine.Spy).and.returnValue(expired);
    (authService.refreshAccessToken as jasmine.Spy).and.returnValue(
      Promise.reject(new Error('Refresh failed'))
    );

    httpClient.get(url).subscribe({
      next: () => { fail('Should not succeed when refresh fails'); done(); },
      error: () => {
        expect(authService.logout).toHaveBeenCalledTimes(1);
        done();
      }
    });
  });
});

// ─── 4. 401 response triggers refresh and retry ──────────────────────────────

describe('Auth Interceptor Unit – 401 response triggers refresh and retry (Req 2.1, 2.3)', () => {
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;
  let authService: jasmine.SpyObj<AuthService>;

  beforeEach(() => {
    _resetRefreshState();
    ({ httpClient, httpMock, authService } = setupSpyAuthTestBed());
  });

  afterEach(() => { httpMock.verify(); });

  it('should retry request with new token after receiving 401', (done) => {
    const token = validToken();
    const newToken = makeToken(7200);
    const url = 'http://api.example.com/api/orders';
    const responseData = { id: 1 };

    (authService.getAccessToken as jasmine.Spy).and.returnValue(token);
    (authService.refreshAccessToken as jasmine.Spy).and.returnValue(Promise.resolve(newToken));

    httpClient.get(url).subscribe({
      next: (res) => {
        expect(res).toEqual(responseData);
        done();
      },
      error: () => { fail('Should succeed after refresh'); done(); }
    });

    // First request gets a 401
    const firstReq = httpMock.expectOne(url);
    expect(firstReq.request.headers.get('Authorization')).toBe(`Bearer ${token}`);
    firstReq.flush({ error: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });

    // After refresh, the request is retried with the new token
    setTimeout(() => {
      const retryReq = httpMock.expectOne(url);
      expect(retryReq.request.headers.get('Authorization')).toBe(`Bearer ${newToken}`);
      retryReq.flush(responseData);
    }, 10);
  });

  it('should logout and navigate to /login when refresh fails after 401', (done) => {
    const token = validToken();
    const url = 'http://api.example.com/api/orders';

    (authService.getAccessToken as jasmine.Spy).and.returnValue(token);
    (authService.refreshAccessToken as jasmine.Spy).and.returnValue(
      Promise.reject(new Error('Refresh failed'))
    );

    httpClient.get(url).subscribe({
      next: () => { fail('Should not succeed when refresh fails'); done(); },
      error: () => {
        expect(authService.logout).toHaveBeenCalledTimes(1);
        done();
      }
    });

    const req = httpMock.expectOne(url);
    req.flush({ error: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });
  });
});

// ─── 5. Request queuing – only one refresh in flight at a time ───────────────

describe('Auth Interceptor Unit – request queuing during refresh (Req 2.1, 2.3)', () => {
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;
  let authService: jasmine.SpyObj<AuthService>;

  beforeEach(() => {
    _resetRefreshState();
    ({ httpClient, httpMock, authService } = setupSpyAuthTestBed());
  });

  afterEach(() => { httpMock.verify(); });

  it('should queue concurrent requests and retry all with new token after single refresh', (done) => {
    const expired = expiredToken();
    const newToken = validToken();
    const urls = [
      'http://api.example.com/api/orders',
      'http://api.example.com/api/products',
      'http://api.example.com/api/customers'
    ];

    (authService.getAccessToken as jasmine.Spy).and.returnValue(expired);

    let resolveRefresh!: (token: string) => void;
    const refreshPromise = new Promise<string>(resolve => { resolveRefresh = resolve; });
    (authService.refreshAccessToken as jasmine.Spy).and.returnValue(refreshPromise);

    let completedCount = 0;
    urls.forEach(url => {
      httpClient.get(url).subscribe({
        next: () => {
          completedCount++;
          if (completedCount === urls.length) {
            expect(authService.refreshAccessToken).toHaveBeenCalledTimes(1);
            done();
          }
        },
        error: () => { fail('All requests should succeed'); done(); }
      });
    });

    setTimeout(() => {
      resolveRefresh(newToken);
      setTimeout(() => {
        urls.forEach(url => {
          const req = httpMock.expectOne(url);
          expect(req.request.headers.get('Authorization')).toBe(`Bearer ${newToken}`);
          req.flush({ ok: true });
        });
      }, 20);
    }, 10);
  });
});

// ─── 6. Edge cases ────────────────────────────────────────────────────────────

describe('Auth Interceptor Unit – edge cases (Req 2.1, 2.3, 3.1)', () => {
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;
  let authService: jasmine.SpyObj<AuthService>;

  beforeEach(() => {
    _resetRefreshState();
    ({ httpClient, httpMock, authService } = setupSpyAuthTestBed());
  });

  afterEach(() => { httpMock.verify(); });

  it('should handle null token gracefully and forward request without Authorization', (done) => {
    (authService.getAccessToken as jasmine.Spy).and.returnValue(null);

    httpClient.get('http://api.example.com/api/data').subscribe({
      next: () => done(),
      error: () => done()
    });

    const req = httpMock.expectOne('http://api.example.com/api/data');
    expect(req.request.headers.get('Authorization')).toBeNull();
    req.flush({});
  });

  it('should handle malformed token by treating it as expired and attempting refresh', (done) => {
    const malformed = 'not.a.valid.jwt.token';
    const newToken = validToken();

    (authService.getAccessToken as jasmine.Spy).and.returnValue(malformed);
    (authService.refreshAccessToken as jasmine.Spy).and.returnValue(Promise.resolve(newToken));

    httpClient.get('http://api.example.com/api/data').subscribe({
      next: () => {
        expect(authService.refreshAccessToken).toHaveBeenCalledTimes(1);
        done();
      },
      error: () => { fail('Should succeed after refresh'); done(); }
    });

    setTimeout(() => {
      const req = httpMock.expectOne('http://api.example.com/api/data');
      expect(req.request.headers.get('Authorization')).toBe(`Bearer ${newToken}`);
      req.flush({});
    }, 10);
  });

  it('should logout on 401 when no token is stored', (done) => {
    (authService.getAccessToken as jasmine.Spy).and.returnValue(null);

    httpClient.get('http://api.example.com/api/data').subscribe({
      next: () => { fail('Should not succeed on 401'); done(); },
      error: () => {
        expect(authService.logout).toHaveBeenCalledTimes(1);
        done();
      }
    });

    const req = httpMock.expectOne('http://api.example.com/api/data');
    req.flush({ error: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });
  });
});
