import { Component, OnInit, OnDestroy, inject, NgZone } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService, Species, ButterflyFamily, SpeciesPage } from '../../services/api.service';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-species-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './species-list.component.html',
  styleUrls: ['./species-list.component.scss']
})
export class SpeciesListComponent implements OnInit, OnDestroy {
  private apiService = inject(ApiService);
  private router = inject(Router);
  private toastService = inject(ToastService);
  private ngZone = inject(NgZone);
  private http = inject(HttpClient);

  species: Species[] = [];
  families: ButterflyFamily[] = [];
  loading = false;
  error: string | null = null;

  // Pagination
  currentPage = 0;
  pageSize = 20;
  totalPages = 0;
  totalElements = 0;

  // Filters
  selectedFamilyId: number | null = null;
  searchQuery = '';

  // Photos: map of speciesId → photo URL (null = no photo found, undefined = not yet fetched)
  photoMap: { [id: string]: string | null } = {};
  private photoOverrides: { [id: string]: string } = {};
  private photoLoadQueue: string[] = [];
  private photoLoadTimer: ReturnType<typeof setTimeout> | null = null;
  private static readonly PHOTO_CONCURRENCY = 4;
  private activePhotoRequests = 0;

  ngOnInit(): void {
    this.loadFamilies();
    this.loadPhotoOverrides();
  }

  private loadPhotoOverrides(): void {
    this.http.get<{ [id: string]: string }>('/assets/species-card-photo-overrides.json').subscribe({
      next: (overrides) => {
        this.photoOverrides = Object.fromEntries(
          Object.entries(overrides || {}).filter(([_, url]) => !!url && url.trim().length > 0)
        );
        this.loadSpecies();
      },
      error: () => {
        this.photoOverrides = {};
        this.loadSpecies();
      }
    });
  }

  ngOnDestroy(): void {
    if (this.photoLoadTimer) clearTimeout(this.photoLoadTimer);
  }

  loadFamilies(): void {
    this.apiService.getFamilies().subscribe({
      next: (families) => { this.families = families; },
      error: (error) => { console.error('Error loading families:', error); }
    });
  }

  loadSpecies(): void {
    this.loading = true;
    this.error = null;

    const params = {
      page: this.currentPage,
      size: this.pageSize,
      ...(this.selectedFamilyId && { familyId: this.selectedFamilyId }),
      ...(this.searchQuery && { q: this.searchQuery })
    };

    this.apiService.getSpecies(params).subscribe({
      next: (response: SpeciesPage) => {
        this.species = response.content;
        this.totalPages = response.totalPages;
        this.totalElements = response.totalElements;
        this.loading = false;
        // Apply curated card photo overrides first, then lazy-load anything without an override.
        response.content.forEach(sp => {
          const override = this.photoOverrides[sp.id];
          if (override) this.photoMap[sp.id] = override;
        });

        const idsToLoad = response.content
          .filter(sp => !sp.placeholder)
          .map(sp => sp.id)
          .filter(id => !(id in this.photoMap));
        this.queuePhotoLoad(idsToLoad);
      },
      error: (error) => {
        this.toastService.error(error.message || 'Failed to load species');
        this.error = error.message;
        this.loading = false;
      }
    });
  }

  // -------- Lazy photo loading --------

  private queuePhotoLoad(ids: string[]): void {
    this.photoLoadQueue.push(...ids);
    if (this.photoLoadTimer) clearTimeout(this.photoLoadTimer);
    // Small delay so the grid renders first, then load photos
    this.photoLoadTimer = setTimeout(() => this.drainPhotoQueue(), 300);
  }

  private drainPhotoQueue(): void {
    while (this.activePhotoRequests < SpeciesListComponent.PHOTO_CONCURRENCY && this.photoLoadQueue.length > 0) {
      const id = this.photoLoadQueue.shift()!;
      if (id in this.photoMap) continue; // already fetched
      this.activePhotoRequests++;
      this.apiService.getSpeciesPhotos(id).subscribe({
        next: (photos) => {
          this.ngZone.run(() => {
            this.photoMap[id] = this.photoOverrides[id] ?? (photos.length > 0 ? photos[0].url : null);
            this.activePhotoRequests--;
            this.drainPhotoQueue();
          });
        },
        error: () => {
          this.ngZone.run(() => {
            this.photoMap[id] = null;
            this.activePhotoRequests--;
            this.drainPhotoQueue();
          });
        }
      });
    }
  }

  getPhotoUrl(id: string): string | null {
    return this.photoMap[id] ?? null;
  }

  isPhotoLoading(id: string): boolean {
    return !(id in this.photoMap);
  }

  // -------- Filter / pagination --------

  onFamilyChange(): void {
    this.currentPage = 0;
    this.loadSpecies();
  }

  onSearch(): void {
    this.currentPage = 0;
    this.loadSpecies();
  }

  clearSearch(): void {
    this.searchQuery = '';
    this.selectedFamilyId = null;
    this.currentPage = 0;
    this.loadSpecies();
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadSpecies();
    }
  }

  previousPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadSpecies();
    }
  }

  goToDetail(id: string): void {
    this.router.navigate(['/species', id]);
  }

  getConservationStatusClass(status: string): string {
    return `status-${status.toLowerCase().replace(/[^a-z0-9]/g, '-')}`;
  }

  getMonthName(month: number): string {
    const months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
    return months[month - 1] || '';
  }
}
