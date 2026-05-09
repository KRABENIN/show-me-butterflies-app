import { Component, OnInit, OnDestroy, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ApiService, Species } from '../../services/api.service';
import { OfflineDbService, CachedSpecies } from '../../services/offline-db.service';
import { ToastService } from '../../services/toast.service';

export interface SpeciesPhoto {
  url: string;
  attribution?: string;
  license?: string;
  source?: string;
}

@Component({
  selector: 'app-species-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './species-detail.component.html',
  styleUrls: ['./species-detail.component.scss']
})
export class SpeciesDetailComponent implements OnInit {
  species: Species | null = null;
  photos: SpeciesPhoto[] = [];
  loading = true;
  loadingPhotos = false;
  error: string | null = null;
  
  // Lightbox
  selectedPhoto: SpeciesPhoto | null = null;
  selectedPhotoIndex = 0;

  private toastService = inject(ToastService);

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private apiService: ApiService,
    private offlineDb: OfflineDbService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadSpecies(id);
    } else {
      this.error = 'Species ID not provided';
      this.loading = false;
    }
  }

  async loadSpecies(id: string): Promise<void> {
    this.loading = true;
    this.error = null;

    // Try API first, fallback to offline cache
    this.apiService.getSpeciesById(id).subscribe({
      next: (species) => {
        this.species = species;
        this.loading = false;
        this.loadPhotos(id);
      },
      error: async (err) => {
        // Try offline fallback
        try {
          const cached = await this.offlineDb.getSpeciesById(id);
          if (cached) {
            this.species = this.cachedToSpecies(cached);
            this.loading = false;
            this.loadPhotosFromCache(id);
          } else {
            this.error = 'Species not found';
            this.loading = false;
          }
        } catch (e) {
          this.error = err.message || 'Failed to load species';
          this.loading = false;
        }
      }
    });
  }

  loadPhotos(speciesId: string): void {
    if (!this.species) return;
    
    this.loadingPhotos = true;
    this.apiService.getSpeciesPhotos(speciesId).subscribe({
      next: (photos) => {
        this.photos = photos;
        this.loadingPhotos = false;
        // Cache photos for offline use
        this.cachePhotos(speciesId, photos);
      },
      error: async (err) => {
        // Try offline cache
        await this.loadPhotosFromCache(speciesId);
        this.loadingPhotos = false;
      }
    });
  }

  async loadPhotosFromCache(speciesId: string): Promise<void> {
    try {
      const cached = await this.offlineDb.getMetadata(`photos_${speciesId}`);
      if (cached && Array.isArray(cached)) {
        this.photos = cached;
      }
    } catch (e) {
      console.warn('Failed to load cached photos', e);
    }
  }

  async cachePhotos(speciesId: string, photos: SpeciesPhoto[]): Promise<void> {
    try {
      await this.offlineDb.setMetadata(`photos_${speciesId}`, photos);
    } catch (e) {
      console.warn('Failed to cache photos', e);
    }
  }

  // ========== Lightbox ==========

  openLightbox(photo: SpeciesPhoto, index: number): void {
    this.selectedPhoto = photo;
    this.selectedPhotoIndex = index;
  }

  closeLightbox(): void {
    this.selectedPhoto = null;
  }

  prevPhoto(): void {
    if (this.selectedPhotoIndex > 0) {
      this.selectedPhotoIndex--;
      this.selectedPhoto = this.photos[this.selectedPhotoIndex];
    }
  }

  nextPhoto(): void {
    if (this.selectedPhotoIndex < this.photos.length - 1) {
      this.selectedPhotoIndex++;
      this.selectedPhoto = this.photos[this.selectedPhotoIndex];
    }
  }

  // ========== Utilities ==========

  getConservationStatusClass(status: string): string {
    return `status-${status.toLowerCase().replace(/[^a-z0-9]/g, '-')}`;
  }

  getConservationStatusLabel(status: string): string {
    return status.replace(/_/g, ' ');
  }

  getMonthName(month: number): string {
    const months = [
      'January', 'February', 'March', 'April', 'May', 'June',
      'July', 'August', 'September', 'October', 'November', 'December'
    ];
    return months[month - 1] || '';
  }

  getFlightPeriod(): string {
    if (!this.species) return '';
    return `${this.getMonthName(this.species.flightPeriodStart)} - ${this.getMonthName(this.species.flightPeriodEnd)}`;
  }

  private cachedToSpecies(cached: CachedSpecies): Species {
    return {
      id: cached.id,
      commonName: cached.commonName,
      scientificName: cached.scientificName,
      conservationStatus: cached.conservationStatus,
      speciesOfGreatestConcern: cached.speciesOfGreatestConcern,
      wingspanMinMm: cached.wingspanMinMm,
      wingspanMaxMm: cached.wingspanMaxMm,
      flightPeriodStart: cached.flightPeriodStart,
      flightPeriodEnd: cached.flightPeriodEnd,
      broodsPerYear: cached.broodsPerYear,
      familyId: cached.familyId,
      familyName: cached.familyName,
      familyCommonName: cached.familyCommonName,
      createdAt: cached.createdAt
    };
  }

  // ========== External Link URLs ==========

  getINatSearchUrl(): string {
    if (!this.species) return '';
    return 'https://www.inaturalist.org/search?q=' + encodeURIComponent(this.species.scientificName);
  }

  getButterflyMothsUrl(): string {
    if (!this.species) return '';
    return 'https://www.butterfliesandmoths.org/species?name=' + encodeURIComponent(this.species.scientificName);
  }

  getWikipediaUrl(): string {
    if (!this.species) return '';
    return 'https://en.wikipedia.org/wiki/' + encodeURIComponent(this.species.scientificName.replace(' ', '_'));
  }
}
