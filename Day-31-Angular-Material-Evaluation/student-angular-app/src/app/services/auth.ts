import { Injectable, signal } from '@angular/core';

export interface AuthUser { name: string; email: string; role: string; }
const KEY = 'student-angular-user';

// Demo login for the routing exercise: any name/email signs in and
// the user is kept in localStorage. Real authentication belongs to
// the backend (Spring Security / JWT in the capstone).
@Injectable({ providedIn: 'root' })
export class Auth {
  readonly user = signal<AuthUser | null>(this.read());
  isLoggedIn(): boolean { return this.user() !== null; }
  login(user: AuthUser): void {
    this.user.set(user);
    localStorage.setItem(KEY, JSON.stringify(user));
  }
  logout(): void {
    this.user.set(null);
    localStorage.removeItem(KEY);
  }
  private read(): AuthUser | null {
    try {
      const raw = localStorage.getItem(KEY);
      return raw ? (JSON.parse(raw) as AuthUser) : null;
    } catch { return null; }
  }
}
