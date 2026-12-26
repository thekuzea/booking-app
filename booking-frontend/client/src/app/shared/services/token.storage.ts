import { Injectable } from '@angular/core';

const TOKEN_KEY = 'AuthToken';
const USERNAME_KEY = 'AuthUsername';

interface JwtClaims {
  scopes?: unknown;
}

@Injectable({ providedIn: 'root' })
export class TokenStorage {
  signOut(): void {
    window.sessionStorage.removeItem(TOKEN_KEY);
    window.sessionStorage.removeItem(USERNAME_KEY);
  }

  saveToken(token: string, username: string): void {
    window.sessionStorage.removeItem(TOKEN_KEY);
    window.sessionStorage.setItem(TOKEN_KEY, token);
    window.sessionStorage.setItem(USERNAME_KEY, username);
  }

  getToken(): string | null {
    return window.sessionStorage.getItem(TOKEN_KEY);
  }

  getUsername(): string | null {
    return window.sessionStorage.getItem(USERNAME_KEY);
  }

  isAdmin(): boolean {
    const token = this.getToken();
    if (!token) {
      return false;
    }

    try {
      const payload = token.split('.')[1];
      if (!payload) {
        return false;
      }
      const base64 = payload.replace(/-/g, '+').replace(/_/g, '/').padEnd(Math.ceil(payload.length / 4) * 4, '=');
      const claims = JSON.parse(atob(base64)) as JwtClaims;
      return Array.isArray(claims.scopes) && claims.scopes.includes('ROLE_ADMIN');
    } catch {
      return false;
    }
  }

  isAuthenticated(): boolean {
    return this.getToken() !== null;
  }
}
