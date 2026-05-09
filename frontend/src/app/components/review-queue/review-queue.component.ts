import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Subscription } from 'rxjs';

import { ApiService, Observation, ObservationPage, ProjectDto } from '../../services/api.service';
import { ToastService } from '../../services/toast.service';

type VerifyStatus = 'VERIFIED' | 'REJECTED' | 'NEEDS_INFO';

const LAST_PROJECT_KEY = 'mobutterfly_review_queue_last_project';

@Component({
  selector: 'app-review-queue',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './review-queue.component.html',
  styleUrls: ['./review-queue.component.scss']
})
export class ReviewQueueComponent implements OnInit, OnDestroy {
  loading = false;
  loadingProjects = false;
  error: string | null = null;
  noProjectsAvailable = false;

  // Project selection
  myProjects: ProjectDto[] = [];
  selectedProjectId: string | null = null;
  selectedProject: ProjectDto | null = null;

  observations: Observation[] = [];

  pageNumber = 0;
  pageSize = 20;
  totalElements = 0;
  totalPages = 0;

  private sub?: Subscription;

  private toast = inject(ToastService);

  constructor(private api: ApiService, private route: ActivatedRoute, private router: Router) {}

  ngOnInit(): void {
    // Load projects first, then handle routing
    this.loadMyProjects();

    // React to query param changes
    this.sub = this.route.queryParamMap.subscribe((params) => {
      const pid = params.get('projectId');
      this.selectedProjectId = pid;
      this.pageNumber = 0;

      if (!pid) {
        this.observations = [];
        // Will be handled after projects load
        if (!this.loadingProjects && this.myProjects.length > 0) {
          this.selectDefaultProject();
        }
        return;
      }

      // Update selectedProject reference
      this.selectedProject = this.myProjects.find(p => p.id === pid) || null;
      this.load();
    });
  }

  ngOnDestroy(): void {
    this.sub?.unsubscribe();
  }

  /**
   * Load all projects the user has access to
   */
  private loadMyProjects(): void {
    this.loadingProjects = true;
    this.api.getMyProjects().subscribe({
      next: (projects) => {
        this.myProjects = projects;
        this.loadingProjects = false;

        if (projects.length === 0) {
          this.noProjectsAvailable = true;
          return;
        }

        // If we have projects but no projectId in URL, select default
        if (!this.selectedProjectId) {
          this.selectDefaultProject();
        } else {
          // Update selectedProject reference now that we have the list
          this.selectedProject = projects.find(p => p.id === this.selectedProjectId) || null;
        }
      },
      error: () => {
        this.loadingProjects = false;
        this.noProjectsAvailable = true;
      }
    });
  }

  /**
   * Select default project: last used (from localStorage) or most recent
   */
  private selectDefaultProject(): void {
    if (this.myProjects.length === 0) {
      this.noProjectsAvailable = true;
      return;
    }

    // Try localStorage first
    const lastProjectId = localStorage.getItem(LAST_PROJECT_KEY);
    if (lastProjectId) {
      const lastProject = this.myProjects.find(p => p.id === lastProjectId);
      if (lastProject) {
        this.navigateToProject(lastProject.id);
        return;
      }
    }

    // Fall back to first project (API returns most recent first)
    this.navigateToProject(this.myProjects[0].id);
  }

  /**
   * Navigate to a project (updates URL, triggers reload)
   */
  navigateToProject(projectId: string): void {
    // Save to localStorage
    localStorage.setItem(LAST_PROJECT_KEY, projectId);

    this.router.navigate(['/review-queue'], {
      queryParams: { projectId },
      replaceUrl: true
    });
  }

  /**
   * Handle project dropdown change
   */
  onProjectChange(): void {
    if (this.selectedProjectId) {
      this.navigateToProject(this.selectedProjectId);
    }
  }

  load(pageNumber: number = this.pageNumber): void {
    if (!this.selectedProjectId) return;

    this.loading = true;
    this.error = null;
    this.noProjectsAvailable = false;
    this.pageNumber = pageNumber;

    this.api.getReviewQueue({
      projectId: this.selectedProjectId,
      page: this.pageNumber,
      size: this.pageSize
    }).subscribe({
      next: (res: ObservationPage) => {
        this.observations = res.content ?? [];
        this.totalElements = res.totalElements ?? 0;
        this.totalPages = res.totalPages ?? 0;
        this.loading = false;
      },
      error: (err: any) => {
        this.loading = false;
        this.error = err?.message ?? 'Failed to load review queue.';
        this.toast.error(this.error!);
      }
    });
  }

  verify(obs: Observation, status: VerifyStatus, notes?: string): void {
    this.api.verifyObservation(obs.id, { status, notes: notes ?? null }).subscribe({
      next: () => this.load(this.pageNumber),
      error: (err: any) => {
        this.error = err?.message ?? 'Failed to update verification status.';
        this.toast.error(this.error!);
      }
    });
  }

  // Quick action with optional prompt for notes
  quickVerify(obs: Observation, status: VerifyStatus): void {
    if (status === 'REJECTED' || status === 'NEEDS_INFO') {
      const notes = prompt(`Add a note for "${status === 'REJECTED' ? 'Rejection' : 'Needs Info'}" (optional):`);
      this.verify(obs, status, notes || undefined);
    } else {
      this.verify(obs, status);
    }
  }

  formatDate(value?: string | null): string {
    if (!value) return '';
    const d = new Date(value);
    return isNaN(d.getTime()) ? '' : d.toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric'
    });
  }

  displayDate(obs: Observation): string {
    return this.formatDate(obs.surveyStartedAt || obs.createdAt);
  }

  statusBadgeClass(status?: string): string {
    switch (status) {
      case 'VERIFIED': return 'badge bg-success';
      case 'REJECTED': return 'badge bg-danger';
      case 'NEEDS_INFO': return 'badge bg-warning text-dark';
      default: return 'badge bg-secondary';
    }
  }

  getLocationDisplay(obs: Observation): string {
    if (obs.siteName) return obs.siteName;
    if (obs.surveyLocationName) return obs.surveyLocationName;
    return 'Unknown location';
  }
}
