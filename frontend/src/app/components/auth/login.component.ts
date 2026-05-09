import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  isLoginMode = true;
  email = '';
  password = '';
  confirmPassword = '';
  loading = false;
  error: string | null = null;
  success: string | null = null;

  private returnUrl: string;

  constructor(
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.returnUrl = this.route.snapshot.queryParams['returnUrl'] || '/dashboard';

    // If navigated to /register, start in register mode
    if (this.router.url.startsWith('/register')) {
      this.isLoginMode = false;
    }

    // Redirect if already logged in
    if (this.authService.isLoggedIn()) {
      this.router.navigate([this.returnUrl]);
    }
  }

  toggleMode(): void {
    this.isLoginMode = !this.isLoginMode;
    this.error = null;
    this.success = null;
  }

  onSubmit(): void {
    this.error = null;
    this.success = null;

    if (!this.email || !this.password) {
      this.error = 'Please fill in all fields';
      return;
    }

    if (!this.isLoginMode && this.password !== this.confirmPassword) {
      this.error = 'Passwords do not match';
      return;
    }

    if (!this.isLoginMode && this.password.length < 8) {
      this.error = 'Password must be at least 8 characters';
      return;
    }

    this.loading = true;

    if (this.isLoginMode) {
      this.authService.login({ email: this.email, password: this.password })
        .subscribe({
          next: () => {
            this.router.navigate([this.returnUrl]);
          },
          error: (err) => {
            this.error = err.message;
            this.loading = false;
          }
        });
    } else {
      this.authService.register({ email: this.email, password: this.password })
        .subscribe({
          next: () => {
            this.router.navigate([this.returnUrl]);
          },
          error: (err) => {
            this.error = err.message;
            this.loading = false;
          }
        });
    }
  }
}
