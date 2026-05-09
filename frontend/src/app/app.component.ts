import { Component, OnInit, OnDestroy, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from './services/auth.service';


import { ToastContainerComponent } from './components/shared/toast-container.component';
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive, ToastContainerComponent],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent implements OnInit, OnDestroy {
  private router = inject(Router);
  private authService = inject(AuthService);

  title = 'Missouri Butterfly Survey';
  isOnline = navigator.onLine;
  currentYear = new Date().getFullYear();
  showUserMenu = false;

  private onlineHandler = (): void => { this.isOnline = true; };
  private offlineHandler = (): void => { this.isOnline = false; };

  
  // Store a stable reference so removeEventListener works correctly
  private documentClickHandler = (): void => { this.closeDropdown(); };
ngOnInit(): void {
    window.addEventListener('online', this.onlineHandler);
    window.addEventListener('offline', this.offlineHandler);

    // Close dropdown when clicking outside
    document.addEventListener('click', this.documentClickHandler);
  }

  ngOnDestroy(): void {
    window.removeEventListener('online', this.onlineHandler);
    window.removeEventListener('offline', this.offlineHandler);
    document.removeEventListener('click', this.documentClickHandler);
  }

  get isAuthenticated(): boolean {
    return this.authService.isAuthenticated();
  }

  get userEmail(): string {
    return this.authService.currentUser()?.email || '';
  }

  get userInitial(): string {
    const email = this.userEmail;
    return email ? email.charAt(0).toUpperCase() : '?';
  }

  toggleUserMenu(event: Event): void {
    event.stopPropagation();
    this.showUserMenu = !this.showUserMenu;
  }

  closeDropdown(): void {
    this.showUserMenu = false;
  }

  logout(): void {
    this.authService.logout();
    this.showUserMenu = false;
    this.router.navigate(['/field-guide']);
  }
}
