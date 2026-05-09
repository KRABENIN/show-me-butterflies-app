import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ApiService, SurveyPage } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';
import { ToastService } from '../../services/toast.service';

interface DashboardStats {
  totalSurveys: number;
  activeSurveys: number;
  totalObservations: number;
  uniqueSpecies: number;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  private apiService = inject(ApiService);
  private authService = inject(AuthService);
  private router = inject(Router);
  private toastService = inject(ToastService);

  loading = true;
  error: string | null = null;

  stats: DashboardStats = {
    totalSurveys: 0,
    activeSurveys: 0,
    totalObservations: 0,
    uniqueSpecies: 0
  };

  recentSurveys: any[] = [];
  primaryActiveSurvey: any | null = null;

  // Lightweight “recent activity” helpers (computed from loaded surveys)
  surveysLast14Days = 0;
  observationsLast14Days = 0;

  // Optional: show more honest “species recorded” until you have a real endpoint
  uniqueSpeciesEstimated = true;

  ngOnInit(): void {
    this.loadDashboardData();
  }

  get userName(): string {
    return this.authService.currentUser()?.email?.split('@')[0] || 'Naturalist';
  }

  get userEmail(): string {
    return this.authService.currentUser()?.email || '';
  }

  loadDashboardData(): void {
    this.loading = true;
    this.error = null;

    this.apiService.getSurveys(0, 100).subscribe({
      next: (response: SurveyPage) => {
        const surveys = response.content ?? [];

        this.stats.totalSurveys = response.totalElements ?? surveys.length;
        this.stats.activeSurveys = surveys.filter(s => s.open).length;

        this.stats.totalObservations = surveys.reduce(
          (sum, s) => sum + (s.observationCount ?? 0),
          0
        );

        // Temporary estimate (until you add a backend endpoint)
        this.stats.uniqueSpecies = Math.min(this.stats.totalObservations, 25);

        // Recent surveys (ensure newest-first)
        const sorted = [...surveys].sort((a, b) => {
          const ad = new Date(a.startedAt ?? 0).getTime();
          const bd = new Date(b.startedAt ?? 0).getTime();
          return bd - ad;
        });

        this.recentSurveys = sorted.slice(0, 5);

        // Primary “continue” survey: newest open survey
        this.primaryActiveSurvey = sorted.find(s => s.open) ?? null;

        // Simple activity snapshot: last 14 days (based on startedAt)
        const now = Date.now();
        const cutoff = now - 14 * 24 * 60 * 60 * 1000;

        const last14 = sorted.filter(s => {
          const t = new Date(s.startedAt ?? 0).getTime();
          return Number.isFinite(t) && t >= cutoff;
        });

        this.surveysLast14Days = last14.length;
        this.observationsLast14Days = last14.reduce(
          (sum, s) => sum + (s.observationCount ?? 0),
          0
        );

        this.loading = false;
      },
      error: (err: Error) => {
        this.error = err.message;
        this.toastService.error(err.message || 'Failed to load dashboard data');
        this.loading = false;
      }
    });
  }

  /** Navigate to route (Phase 4) */
  navigateTo(route: string): void {
    this.router.navigate([route]);
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric'
    });
  }

  // ---------- UI helper methods (used by template) ----------

  surveyTitle(survey: any): string {
    // Priority: title > siteName > locationName > "Survey: <date>"
    if (survey?.title?.trim()) {
      return survey.title.trim();
    }
    if (survey?.siteName?.trim()) {
      return survey.siteName.trim();
    }
    if (survey?.locationName?.trim()) {
      return survey.locationName.trim();
    }
    if (survey?.startedAt) {
      const date = new Date(survey.startedAt).toLocaleDateString('en-US', {
        month: 'short',
        day: 'numeric',
        year: 'numeric'
      });
      return `Survey: ${date}`;
    }
    return 'Untitled Survey';
  }

  surveySubtitle(survey: any): string {
    const date = survey?.startedAt ? this.formatDate(survey.startedAt) : 'Unknown date';
    const obs = survey?.observationCount ?? 0;
    return `${date} • ${obs} observation${obs === 1 ? '' : 's'}`;
  }

  timeAgo(dateString?: string): string {
    if (!dateString) return '';
    const t = new Date(dateString).getTime();
    if (!Number.isFinite(t)) return '';

    const diff = Date.now() - t;
    const mins = Math.floor(diff / 60000);

    if (mins < 1) return 'just now';
    if (mins < 60) return `${mins}m ago`;

    const hrs = Math.floor(mins / 60);
    if (hrs < 24) return `${hrs}h ago`;

    const days = Math.floor(hrs / 24);
    return `${days}d ago`;
  }

  retryLoad(): void {
    this.loadDashboardData();
  }

  /**
   * Check if a string is a UUID format
   */
  private isUuid(value: string): boolean {
    return /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(value);
  }

  /**
   * Returns the correct route parameter for a survey.
   * Priority: serverId (if present) > id (if UUID) > clientUuid > id (fallback)
   * IMPORTANT: Server-backed surveys should route via server ID for API compatibility
   */
  surveyRouteParam(survey: any): string {
    // Check for serverId (from LocalSurvey when loaded from offline DB)
    if (survey?.serverId) {
      return survey.serverId;
    }

    // If id is a UUID, it's a server ID - prefer it
    if (survey?.id && this.isUuid(survey.id)) {
      return survey.id;
    }

    // Use clientUuid (always a UUID)
    if (survey?.clientUuid) {
      return survey.clientUuid;
    }

    // Fallback to id (convert to string to avoid numeric routing)
    return survey?.id ? String(survey.id) : '';
  }
}