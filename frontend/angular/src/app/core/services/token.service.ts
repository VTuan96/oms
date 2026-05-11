import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class TokenService {
  private readonly REFRESH_THRESHOLD_MS = 5 * 60 * 1000; // 5 minutes

  /**
   * Safely decode a JWT token without verification.
   * Returns the payload object, or null if the token is malformed.
   */
  decodeToken(token: string): any {
    if (!token) return null;
    try {
      const parts = token.split('.');
      if (parts.length !== 3) return null;
      const payload = parts[1];
      // Base64url decode
      const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
      const jsonStr = atob(base64);
      return JSON.parse(jsonStr);
    } catch {
      return null;
    }
  }

  /**
   * Extract the exp claim (seconds since epoch) from a JWT token.
   * Returns 0 if the token is malformed or has no exp claim.
   */
  getTokenExpirationTime(token: string): number {
    const payload = this.decodeToken(token);
    if (!payload || typeof payload.exp !== 'number') return 0;
    return payload.exp;
  }

  /**
   * Returns true if the token is expired (exp <= current time in seconds).
   * Treats malformed tokens as expired.
   */
  isTokenExpired(token: string): boolean {
    const exp = this.getTokenExpirationTime(token);
    if (!exp) return true;
    const nowSeconds = Math.floor(Date.now() / 1000);
    return exp <= nowSeconds;
  }

  /**
   * Returns milliseconds until the token expires.
   * Returns a negative value if the token is already expired.
   * Returns -Infinity for malformed tokens.
   */
  getTimeUntilExpiration(token: string): number {
    const exp = this.getTokenExpirationTime(token);
    if (!exp) return -Infinity;
    const expMs = exp * 1000;
    return expMs - Date.now();
  }

  /**
   * Returns true if the token is expired or will expire within 5 minutes.
   * Treats malformed tokens as needing refresh.
   */
  shouldRefreshToken(token: string): boolean {
    const timeUntil = this.getTimeUntilExpiration(token);
    return timeUntil <= this.REFRESH_THRESHOLD_MS;
  }
}
