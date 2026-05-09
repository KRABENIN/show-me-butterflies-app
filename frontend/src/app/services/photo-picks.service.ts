import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

/**
 * PhotoPicksService
 * 
 * Loads a JSON mapping of speciesId -> public photo URL from assets.
 * Used to provide cover images for Field Guide and Observations list
 * without requiring authentication (public URLs like iNaturalist).
 * 
 * Usage:
 *   coverUrl(speciesId) returns string | null
 */
@Injectable({
  providedIn: 'root'
})
export class PhotoPicksService {
  private http = inject(HttpClient);
  private picks: Record<string, string> = {};
  private loaded = false;

  constructor() {
    this.loadPicks();
  }

  /**
   * Load photo picks from assets JSON file.
   * Fails silently if file is missing or invalid.
   */
  private loadPicks(): void {
    this.http.get<Record<string, string>>('assets/species-photo-picks.json').subscribe({
      next: (data) => {
        if (data && typeof data === 'object') {
          this.picks = data;
        }
        this.loaded = true;
      },
      error: () => {
        // Fail silently - no photo picks is fine
        this.picks = {};
        this.loaded = true;
      }
    });
  }

  /**
   * Get cover photo URL for a species by ID.
   * @param speciesId - The species ID (string, number, null, or undefined)
   * @returns The public photo URL if one is configured, null otherwise
   */
  coverUrl(speciesId: string | number | null | undefined): string | null {
    if (speciesId == null) {
      return null;
    }
    const key = String(speciesId);
    return this.picks[key] || null;
  }

  /**
   * Check if service has loaded (for debugging)
   */
  isLoaded(): boolean {
    return this.loaded;
  }
}
