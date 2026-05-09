import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ApiService, Species } from '../../services/api.service';
import { OfflineDbService, LocalObservation } from '../../services/offline-db.service';
import { ToastService } from '../../services/toast.service';

interface RecordedSpecies {
  id: string;
  commonName: string;
  scientificName: string;
  observationCount: number;
}

@Component({
  selector: 'app-recorded-species',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './recorded-species.component.html',
  styleUrls: ['./recorded-species.component.scss']
})
export class RecordedSpeciesComponent implements OnInit {
  private offlineDb = inject(OfflineDbService);
  private apiService = inject(ApiService);
  private router = inject(Router);
  private toastService = inject(ToastService);

  loading = true;
  error: string | null = null;
  recordedSpecies: RecordedSpecies[] = [];

  ngOnInit(): void {
    this.loadRecordedSpecies();
  }

  async loadRecordedSpecies(): Promise<void> {
    this.loading = true;
    this.error = null;

    try {
      // Get all observations from offline DB first
      const allObservations = await this.offlineDb.getAllObservations();

      if (allObservations.length === 0) {
        // No offline data — fall back to the server API
        await this.loadFromApi();
      } else {
        await this.buildFromOfflineObservations(allObservations);
      }

      this.loading = false;
    } catch (err) {
      this.error = 'Failed to load recorded species.';
      this.toastService.error(this.error);
      this.loading = false;
    }
  }

  /**
   * Build the recorded species list from locally-cached IndexedDB observations.
   * For each unique species, attempts offline lookup first, then API, then uses
   * the embedded name from the observation as a last resort.
   */
  private async buildFromOfflineObservations(allObservations: LocalObservation[]): Promise<void> {
    const speciesMap = new Map<string, { count: number; obs: LocalObservation }>();

    for (const obs of allObservations) {
      if (obs.speciesId) {
        const existing = speciesMap.get(obs.speciesId);
        if (existing) {
          existing.count++;
        } else {
          speciesMap.set(obs.speciesId, { count: 1, obs });
        }
      }
    }

    const speciesList: RecordedSpecies[] = [];

    for (const [speciesId, data] of speciesMap.entries()) {
      try {
        const species = await this.offlineDb.getSpeciesById(speciesId);

        if (species) {
          speciesList.push({
            id: speciesId,
            commonName: species.commonName,
            scientificName: species.scientificName,
            observationCount: data.count
          });
        } else {
          // Species not cached offline — try API
          try {
            const apiSpecies = await firstValueFrom(this.apiService.getSpeciesById(speciesId));
            speciesList.push({
              id: speciesId,
              commonName: apiSpecies?.commonName || data.obs.speciesCommonName || 'Unknown Species',
              scientificName: apiSpecies?.scientificName || data.obs.speciesScientificName || '',
              observationCount: data.count
            });
          } catch {
            // Use embedded name from observation as last resort
            speciesList.push({
              id: speciesId,
              commonName: data.obs.speciesCommonName || 'Unknown Species',
              scientificName: data.obs.speciesScientificName || '',
              observationCount: data.count
            });
          }
        }
      } catch {
        speciesList.push({
          id: speciesId,
          commonName: data.obs.speciesCommonName || 'Unknown Species',
          scientificName: data.obs.speciesScientificName || '',
          observationCount: data.count
        });
      }
    }

    this.recordedSpecies = speciesList.sort((a, b) =>
      a.commonName.localeCompare(b.commonName)
    );
  }

  /**
   * Fallback: build the recorded species list directly from the server API.
   * Used when there is no local IndexedDB data (online-only users).
   * Fetches up to 1 000 observations in a single call — sufficient for a life-list view.
   */
  private async loadFromApi(): Promise<void> {
    try {
      const page = await firstValueFrom(this.apiService.getMyObservations({ size: 1000 }));
      const speciesMap = new Map<string, { count: number; commonName: string; scientificName: string }>();

      for (const obs of page.content) {
        if (obs.speciesId) {
          const existing = speciesMap.get(obs.speciesId);
          if (existing) {
            existing.count++;
          } else {
            speciesMap.set(obs.speciesId, {
              count: 1,
              commonName: obs.speciesCommonName || 'Unknown Species',
              scientificName: obs.speciesScientificName || ''
            });
          }
        }
      }

      this.recordedSpecies = Array.from(speciesMap.entries())
        .map(([id, data]) => ({
          id,
          commonName: data.commonName,
          scientificName: data.scientificName,
          observationCount: data.count
        }))
        .sort((a, b) => a.commonName.localeCompare(b.commonName));
    } catch (err) {
      this.error = 'Failed to load recorded species from server.';
      this.toastService.error(this.error);
    }
  }

  goBack(): void {
    this.router.navigate(['/dashboard']);
  }

  goToSpeciesDetail(speciesId: string): void {
    this.router.navigate(['/species', speciesId]);
  }
}
