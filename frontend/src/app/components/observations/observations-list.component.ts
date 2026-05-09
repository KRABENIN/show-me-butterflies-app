import { Component, OnInit, OnDestroy, inject, signal, computed, NgZone } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService, Observation, ObservationPage, ButterflyFamily, ObservationStats } from '../../services/api.service';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-observations-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './observations-list.component.html',
  styleUrls: ['./observations-list.component.scss']
})
export class ObservationsListComponent implements OnInit, OnDestroy {
  private api = inject(ApiService);
  private toast = inject(ToastService);
  private router = inject(Router);
  private ngZone = inject(NgZone);

  // Photos: speciesId -> URL (null = no photo, undefined = not yet fetched)
  photoMap: Record<string, string | null> = {};
  private photoQueue: string[] = [];
  private photoTimer: ReturnType<typeof setTimeout> | null = null;
  private activePhotoReqs = 0;
  private static readonly PHOTO_CONCURRENCY = 4;

  // Data signals
  observations = signal<Observation[]>([]);
  families = signal<ButterflyFamily[]>([]);
  stats = signal<ObservationStats | null>(null);

  // Pagination
  currentPage = signal(0);
  totalPages = signal(0);
  totalElements = signal(0);
  pageSize = 20;

  // Filters
  searchQuery = '';
  selectedFamilyId: number | null = null;
  startDate = '';
  endDate = '';

  // UI state
  loading = signal(true);
  error = signal<string | null>(null);

  // Computed
  hasFiltersApplied = computed(() => {
    return this.searchQuery.trim() !== '' || 
           this.selectedFamilyId !== null ||
           this.startDate !== '' ||
           this.endDate !== '';
  });

  ngOnInit(): void {
    this.loadFamilies();
    this.loadStats();
    this.loadObservations();
  }

  loadFamilies(): void {
    this.api.getFamilies().subscribe({
      next: (families) => this.families.set(families),
      error: (err) => console.warn('Could not load families:', err)
    });
  }

  loadStats(): void {
    this.api.getMyObservationStats().subscribe({
      next: (stats) => this.stats.set(stats),
      error: (err) => console.warn('Could not load stats:', err)
    });
  }

  loadObservations(): void {
    this.loading.set(true);
    this.error.set(null);

    this.api.getMyObservations({
      page: this.currentPage(),
      size: this.pageSize,
      q: this.searchQuery.trim() || undefined,
      familyId: this.selectedFamilyId ?? undefined,
      startDate: this.startDate || undefined,
      endDate: this.endDate || undefined
    }).subscribe({
      next: (page: ObservationPage) => {
        this.observations.set(page.content);
        this.totalPages.set(page.totalPages);
        this.totalElements.set(page.totalElements);
        this.loading.set(false);
        // Queue photo loads for species not yet fetched
        const idsToLoad = page.content
          .map(o => String(o.speciesId))
          .filter(id => id && !(id in this.photoMap));
        this.queuePhotoLoad([...new Set(idsToLoad)]);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load observations');
        this.loading.set(false);
        this.toast.error('Failed to load observations');
      }
    });
  }

  ngOnDestroy(): void {
    if (this.photoTimer) clearTimeout(this.photoTimer);
  }

  // ── Lazy photo loading (same pattern as Field Guide) ──────────────────────

  private queuePhotoLoad(ids: string[]): void {
    this.photoQueue.push(...ids);
    if (this.photoTimer) clearTimeout(this.photoTimer);
    this.photoTimer = setTimeout(() => this.drainPhotoQueue(), 300);
  }

  private drainPhotoQueue(): void {
    while (
      this.activePhotoReqs < ObservationsListComponent.PHOTO_CONCURRENCY &&
      this.photoQueue.length > 0
    ) {
      const id = this.photoQueue.shift()!;
      if (id in this.photoMap) continue;
      this.activePhotoReqs++;
      this.api.getSpeciesPhotos(id).subscribe({
        next: (photos) => {
          this.ngZone.run(() => {
            this.photoMap[id] = photos.length > 0 ? photos[0].url : null;
            this.activePhotoReqs--;
            this.drainPhotoQueue();
          });
        },
        error: () => {
          this.ngZone.run(() => {
            this.photoMap[id] = null;
            this.activePhotoReqs--;
            this.drainPhotoQueue();
          });
        }
      });
    }
  }

  getPhotoUrl(speciesId: string | number | null | undefined): string | null {
    if (speciesId == null) return null;
    return this.photoMap[String(speciesId)] ?? null;
  }

  isPhotoLoading(speciesId: string | number | null | undefined): boolean {
    if (speciesId == null) return false;
    return !(String(speciesId) in this.photoMap);
  }

  applyFilters(): void {
    this.currentPage.set(0);
    this.loadObservations();
  }

  clearFilters(): void {
    this.searchQuery = '';
    this.selectedFamilyId = null;
    this.startDate = '';
    this.endDate = '';
    this.currentPage.set(0);
    this.loadObservations();
  }

  goToPage(page: number): void {
    if (page >= 0 && page < this.totalPages()) {
      this.currentPage.set(page);
      this.loadObservations();
      window.scrollTo({ top: 0, behavior: 'smooth' });
    }
  }

  formatDate(dateString: string | undefined): string {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  }

  formatTime(dateString: string | undefined): string {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleTimeString('en-US', {
      hour: 'numeric',
      minute: '2-digit'
    });
  }

  getLifeStageLabel(stage: string | undefined): string {
    if (!stage) return '';
    const labels: Record<string, string> = {
      'EGG': '🥚 Egg',
      'LARVA': '🐛 Larva',
      'PUPA': '🪺 Pupa',
      'ADULT': '🦋 Adult',
      'UNKNOWN': '❓ Unknown'
    };
    return labels[stage] || stage;
  }

  getConfidenceBadgeClass(confidence: string | undefined): string {
    if (!confidence) return 'bg-secondary';
    const classes: Record<string, string> = {
      'HIGH': 'bg-success',
      'MEDIUM': 'bg-warning text-dark',
      'LOW': 'bg-danger'
    };
    return classes[confidence] || 'bg-secondary';
  }

  getVerificationBadgeClass(status: string | undefined): string {
    if (!status) return 'bg-secondary';
    const classes: Record<string, string> = {
      'VERIFIED': 'bg-success',
      'REJECTED': 'bg-danger',
      'NEEDS_INFO': 'bg-warning text-dark',
      'UNREVIEWED': 'bg-secondary'
    };
    return classes[status] || 'bg-secondary';
  }

  /** Navigate to observation detail (Phase 4) */
  navigateToObservation(obs: Observation, event: Event): void {
    const target = event.target as HTMLElement;
    if (target.closest('button') || target.closest('a')) {
      return;
    }
    this.router.navigate(['/observations', obs.id]);
  }

  /** Keyboard navigation (Phase 4) */
  onObservationCardKeydown(event: KeyboardEvent, obs: Observation): void {
    if (event.key === 'Enter' || event.key === ' ') {
      event.preventDefault();
      this.router.navigate(['/observations', obs.id]);
    }
  }

  deleteObservation(obs: Observation, event: Event): void {
    event.preventDefault();
    event.stopPropagation();

    if (!confirm(`Delete observation of ${obs.speciesCommonName}?`)) {
      return;
    }

    this.api.deleteObservation(obs.id).subscribe({
      next: () => {
        this.observations.update(list => list.filter(o => o.id !== obs.id));
        this.totalElements.update(n => n - 1);
        this.toast.success('Observation deleted');
        
        // Update stats
        this.loadStats();
      },
      error: (err) => {
        this.toast.error(err.message || 'Failed to delete observation');
      }
    });
  }

  // Pagination helpers
  get pages(): number[] {
    const total = this.totalPages();
    const current = this.currentPage();
    const pages: number[] = [];
    
    // Show max 5 page numbers
    let start = Math.max(0, current - 2);
    let end = Math.min(total, start + 5);
    
    if (end - start < 5) {
      start = Math.max(0, end - 5);
    }
    
    for (let i = start; i < end; i++) {
      pages.push(i);
    }
    
    return pages;
  }
}
