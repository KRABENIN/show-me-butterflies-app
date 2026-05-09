import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap, catchError, throwError } from 'rxjs';
import { environment } from '../../environments/environment';

export interface AuthResponse {
  userId: string;
  email: string;
  token: string;
  tokenType: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly baseUrl = environment.apiBaseUrl;
  private readonly TOKEN_KEY = 'mo_butterfly_token';
  private readonly USER_KEY = 'mo_butterfly_user';

  // Reactive state using signals
  private tokenSignal = signal<string | null>(this.getStoredToken());
  private userSignal = signal<{ userId: string; email: string } | null>(this.getStoredUser());

  // Computed values
  isAuthenticated = computed(() => !!this.tokenSignal());
  currentUser = computed(() => this.userSignal());
  token = computed(() => this.tokenSignal());

  constructor(private http: HttpClient) {}

  /**
   * Register a new user
   */
  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.baseUrl}/auth/register`, request)
      .pipe(
        tap(response => this.handleAuthSuccess(response)),
        catchError(this.handleError)
      );
  }

  /**
   * Login with email and password
   */
  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.baseUrl}/auth/login`, request)
      .pipe(
        tap(response => this.handleAuthSuccess(response)),
        catchError(this.handleError)
      );
  }

  /**
   * Logout - clear stored credentials
   */
  logout(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.USER_KEY);
    this.tokenSignal.set(null);
    this.userSignal.set(null);
  }

  /**
   * Get the current JWT token
   */
  getToken(): string | null {
    return this.tokenSignal();
  }

  /**
   * Check if user is logged in
   */
  isLoggedIn(): boolean {
    return this.isAuthenticated();
  }

  private handleAuthSuccess(response: AuthResponse): void {
    localStorage.setItem(this.TOKEN_KEY, response.token);
    localStorage.setItem(this.USER_KEY, JSON.stringify({
      userId: response.userId,
      email: response.email
    }));
    this.tokenSignal.set(response.token);
    this.userSignal.set({ userId: response.userId, email: response.email });
  }

  private getStoredToken(): string | null {
    if (typeof localStorage === 'undefined') return null;
    return localStorage.getItem(this.TOKEN_KEY);
  }

  private getStoredUser(): { userId: string; email: string } | null {
    if (typeof localStorage === 'undefined') return null;
    const stored = localStorage.getItem(this.USER_KEY);
    return stored ? JSON.parse(stored) : null;
  }

  private handleError(error: any) {
    console.error('Auth Error:', error);
    let message = 'An error occurred';
    if (error.error?.message) {
      message = error.error.message;
    } else if (error.status === 403) {
      message = 'Invalid email or password';
    } else if (error.status === 400) {
      message = error.error?.fieldErrors?.[0]?.message || 'Invalid request';
    }
    return throwError(() => new Error(message));
  }
}
