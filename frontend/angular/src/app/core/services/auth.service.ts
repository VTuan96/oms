import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map, tap, firstValueFrom } from 'rxjs';
import { AppConfigService } from './app-config.service';

export interface CurrentUser {
  id: number;
  name: string;
  mail: string;
  role: string;
}

const ACCESS_TOKEN_KEY = 'oms_token';
const REFRESH_TOKEN_KEY = 'oms_refresh_token';

@Injectable({ providedIn: 'root' })
export class AuthService {
  currentUser = signal<CurrentUser | null>(null);

  private get apiUrl(): string {
    return this.config.apiUrl;
  }

  constructor(private http: HttpClient, private config: AppConfigService) {}

  login(email: string, password: string): Observable<void> {
    return this.http.post<{ data: { token: string; refreshToken?: string; user: CurrentUser } }>(
      `${this.apiUrl}/auth/login`,
      { email, password }
    ).pipe(
      tap(response => {
        const { token, refreshToken, user } = response.data;
        localStorage.setItem(ACCESS_TOKEN_KEY, token);
        if (refreshToken) {
          localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken);
        }
        this.currentUser.set(user);
      }),
      map(() => void 0)
    );
  }

  logout(): void {
    localStorage.removeItem(ACCESS_TOKEN_KEY);
    localStorage.removeItem(REFRESH_TOKEN_KEY);
    this.currentUser.set(null);
  }

  isAuthenticated(): boolean {
    return !!localStorage.getItem(ACCESS_TOKEN_KEY);
  }

  /** @deprecated Use getAccessToken() instead */
  getToken(): string | null {
    return this.getAccessToken();
  }

  getAccessToken(): string | null {
    return localStorage.getItem(ACCESS_TOKEN_KEY);
  }

  getRefreshToken(): string | null {
    return localStorage.getItem(REFRESH_TOKEN_KEY);
  }

  setAccessToken(token: string): void {
    localStorage.setItem(ACCESS_TOKEN_KEY, token);
  }

  setRefreshToken(token: string): void {
    localStorage.setItem(REFRESH_TOKEN_KEY, token);
  }

  /**
   * Exchange the stored refresh token for a new access token.
   * Stores the new access token and returns it.
   * Throws if the refresh token is missing or the server rejects it.
   */
  async refreshAccessToken(): Promise<string> {
    const refreshToken = this.getRefreshToken();
    if (!refreshToken) {
      throw new Error('No refresh token available');
    }

    const response = await firstValueFrom(
      this.http.post<{ data: { token: string; refreshToken?: string } }>(
        `${this.apiUrl}/auth/refresh`,
        { refreshToken }
      )
    );

    const newAccessToken = response.data.token;
    this.setAccessToken(newAccessToken);

    if (response.data.refreshToken) {
      this.setRefreshToken(response.data.refreshToken);
    }

    return newAccessToken;
  }
}
