// src/app/services/auth.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject, tap } from 'rxjs';
import { Router } from '@angular/router'; // Ensure this is imported
import { UserDto } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private baseUrl = 'http://localhost:8080/api/users';

  // FIX 1: Add the missing Subject declaration
  public loginStatusSubject = new BehaviorSubject<boolean>(this.isLoggedIn());

  // FIX 2: Inject Router in the constructor
  constructor(private http: HttpClient, private router: Router) { }

  register(userData: UserDto): Observable<UserDto> {
    return this.http.post<UserDto>(`${this.baseUrl}/register`, userData);
  }

  login(credentials: any): Observable<string> {
    return this.http.post(`${this.baseUrl}/login`, credentials, { responseType: 'text' })
      .pipe(
        tap(token => {
          localStorage.setItem('token', token);
          this.loginStatusSubject.next(true); 
        })
      );
  }

  logout() {
    localStorage.removeItem('token');
    this.loginStatusSubject.next(false); 
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  /** Numeric user id from JWT `userId` claim (re-login after backend adds claims). */
  getCurrentUserId(): number | null {
    const token = this.getToken();
    if (!token) return null;
    try {
      const payloadB64 = token.split('.')[1];
      const base64 = payloadB64.replace(/-/g, '+').replace(/_/g, '/');
      const padded = base64 + '='.repeat((4 - (base64.length % 4)) % 4);
      const payload = JSON.parse(atob(padded)) as { userId?: number | string };
      const id = payload.userId;
      if (typeof id === 'number' && Number.isFinite(id)) return id;
      if (typeof id === 'string') {
        const n = parseInt(id, 10);
        return Number.isFinite(n) ? n : null;
      }
      return null;
    } catch {
      return null;
    }
  }
}