import {
  HttpInterceptorFn,
  HttpRequest,
  HttpHandlerFn,
  HttpEvent,
  HttpErrorResponse
} from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, Subject, throwError, from } from 'rxjs';
import { catchError, switchMap } from 'rxjs/operators';
import { AuthService } from '../services/auth.service';
import { TokenService } from '../services/token.service';

/** Public endpoints that do not require an Authorization header */
const PUBLIC_ENDPOINTS = ['/auth/login', '/auth/register'];

function isPublicEndpoint(url: string): boolean {
  return PUBLIC_ENDPOINTS.some(endpoint => url.includes(endpoint));
}

function addAuthHeader(req: HttpRequest<unknown>, token: string): HttpRequest<unknown> {
  return req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
}

/**
 * Holds the in-flight refresh state.
 * Using an object so it can be mutated by reference inside closures.
 */
const refreshState = {
  isRefreshing: false,
  subject: new Subject<string | null>()
};

/**
 * Wait for the current refresh to finish, then replay the request with the
 * new token (or propagate the error if refresh failed).
 */
function waitForRefreshAndRetry(
  req: HttpRequest<unknown>,
  next: HttpHandlerFn
): Observable<HttpEvent<unknown>> {
  return new Observable(observer => {
    const sub = refreshState.subject.subscribe({
      next: (newToken) => {
        sub.unsubscribe();
        if (newToken) {
          next(addAuthHeader(req, newToken)).subscribe(observer);
        } else {
          observer.error(new HttpErrorResponse({ status: 401, statusText: 'Unauthorized' }));
        }
      },
      error: (err) => {
        sub.unsubscribe();
        observer.error(err);
      }
    });
  });
}

/**
 * Trigger a token refresh, then replay the original request.
 * Ensures only one refresh is in flight at a time; subsequent callers
 * subscribe to refreshState.subject and wait.
 */
function refreshAndRetry(
  req: HttpRequest<unknown>,
  next: HttpHandlerFn,
  authService: AuthService,
  router: Router
): Observable<HttpEvent<unknown>> {
  if (refreshState.isRefreshing) {
    return waitForRefreshAndRetry(req, next);
  }

  refreshState.isRefreshing = true;
  // Create a fresh subject for this refresh cycle so stale subscribers don't interfere
  refreshState.subject = new Subject<string | null>();

  return from(authService.refreshAccessToken()).pipe(
    switchMap((newToken: string) => {
      refreshState.isRefreshing = false;
      refreshState.subject.next(newToken);
      return next(addAuthHeader(req, newToken));
    }),
    catchError((err) => {
      refreshState.isRefreshing = false;
      refreshState.subject.next(null);
      authService.logout();
      router.navigate(['/login']);
      return throwError(() => err);
    })
  );
}

// ─── Functional interceptor ───────────────────────────────────────────────────

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const tokenService = inject(TokenService);
  const router = inject(Router);

  // Public endpoints pass through without modification
  if (isPublicEndpoint(req.url)) {
    return next(req);
  }

  const token = authService.getAccessToken();

  // No token – forward request as-is (unauthenticated)
  if (!token) {
    return next(req).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 401) {
          authService.logout();
          router.navigate(['/login']);
        }
        return throwError(() => error);
      })
    );
  }

  // Token is expired (or will expire within the refresh threshold) – refresh first
  if (tokenService.shouldRefreshToken(token)) {
    return refreshAndRetry(req, next, authService, router);
  }

  // Token is valid – attach header and handle any 401 that comes back
  return next(addAuthHeader(req, token)).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401) {
        return refreshAndRetry(req, next, authService, router);
      }
      return throwError(() => error);
    })
  );
};

/** Reset refresh state – exposed for testing only */
export function _resetRefreshState(): void {
  refreshState.isRefreshing = false;
  refreshState.subject = new Subject<string | null>();
}
