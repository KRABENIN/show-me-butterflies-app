import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-recover',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="container py-5">
      <div class="row justify-content-center">
        <div class="col-md-6 col-lg-5">
          <div class="card shadow-sm">
            <div class="card-body p-4">
              <div class="text-center mb-4">
                <h1 class="h3 mb-1">🔐 Reset Password</h1>
                <p class="text-muted">Recover access to your account</p>
              </div>

              <!-- Coming Soon Notice -->
              <div class="alert alert-info">
                <h5 class="alert-heading mb-2">
                  <span class="me-2">🚧</span>Coming Soon
                </h5>
                <p class="mb-0">
                  Password recovery is not yet available. Please contact the survey administrator
                  if you need help accessing your account.
                </p>
              </div>

              <!-- Email input (disabled for now) -->
              <div class="mb-4">
                <label for="email" class="form-label text-muted">Email address</label>
                <input
                  type="email"
                  class="form-control"
                  id="email"
                  [(ngModel)]="email"
                  name="email"
                  placeholder="you@example.com"
                  disabled
                />
                <div class="form-text">
                  Enter the email address associated with your account.
                </div>
              </div>

              <button
                type="button"
                class="btn btn-secondary w-100 mb-3"
                disabled
              >
                Send Reset Link
              </button>

              <div class="text-center">
                <a routerLink="/login" class="text-decoration-none">
                  ← Back to Sign In
                </a>
              </div>
            </div>
          </div>

          <p class="text-center text-muted mt-3 small">
            Need immediate help?
            <a href="mailto:support@mobutterfly.org" class="text-decoration-none">
              Contact support
            </a>
          </p>
        </div>
      </div>
    </div>
  `
})
export class RecoverComponent {
  email = '';

  // TODO: Implement when backend endpoint is available
  // The backend needs:
  // 1. POST /api/auth/forgot-password - send reset email
  // 2. POST /api/auth/reset-password - reset with token
  // 3. Email service integration
}
