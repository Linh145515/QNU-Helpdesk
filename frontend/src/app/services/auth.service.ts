import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { LoginRequest, LoginResponse } from '../models/auth.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/auth';
  private readonly storageKey = 'currentUser';

  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(
      `${this.apiUrl}/login`,
      request
    ).pipe(
      tap(response => {
        sessionStorage.setItem(
          this.storageKey,
          JSON.stringify(response)
        );
      })
    );
  }

  getCurrentUser(): LoginResponse | null {
    try {
      const stored = sessionStorage.getItem(this.storageKey);

      if (!stored) {
        return null;
      }

      const user: LoginResponse = JSON.parse(stored);

      if (
        !user ||
        typeof user.token !== 'string' ||
        typeof user.username !== 'string' ||
        !['USER', 'TECHNICIAN', 'MANAGER'].includes(user.role) ||
        this.isTokenExpired(user.token)
      ) {
        this.logout();
        return null;
      }

      return user;
    } catch {
      this.logout();
      return null;
    }
  }

  getToken(): string | null {
    return this.getCurrentUser()?.token ?? null;
  }

  isLoggedIn(): boolean {
    return this.getCurrentUser() !== null;
  }

  logout(): void {
    sessionStorage.removeItem(this.storageKey);
  }

  private isTokenExpired(token: string): boolean {
    try {
      const parts = token.split('.');

      if (parts.length !== 3) {
        return true;
      }

      const payload = parts[1]
        .replace(/-/g, '+')
        .replace(/_/g, '/');

      const claims = JSON.parse(atob(payload));

      return typeof claims.exp !== 'number' ||
        claims.exp * 1000 <= Date.now();
    } catch {
      return true;
    }
  }
}