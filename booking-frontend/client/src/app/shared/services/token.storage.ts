import { Injectable } from '@angular/core';

const TOKEN_KEY = 'AuthToken';
const USERNAME_KEY = 'AuthUsername';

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

  isAuthenticated(): boolean {
    return this.getToken() !== null;
  }
}
