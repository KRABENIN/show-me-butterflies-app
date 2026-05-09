import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import {
  ApiService, Survey, CreateSurveyRequest, SiteDto,
  WEATHER_STATUS_OPTIONS, WIND_DIRECTION_OPTIONS, WindDirection
} from '../../services/api.service';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-surveys-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './surveys-list.component.html',
  styleUrls: ['./surveys-list.component.scss']
})
export class SurveysListComponent implements OnInit {
  private api = inject(ApiService);
  private router = inject(Router);
  private toastService = inject(ToastService);

  surveys: Survey[] = [];
  loading = false;

  // Pagination
  currentPage = 0;
  pageSize = 10;
  totalPages = 0;
  totalElements = 0;

  // New Survey Modal
  showNewSurveyModal = false;
  submitting = false;
  availableSites: SiteDto[] = [];
  loadingSites = false;

  // New survey form state
  newSurvey = this.getDefaultForm();

  readonly weatherStatusOptions = WEATHER_STATUS_OPTIONS;
  readonly windDirectionOptions = WIND_DIRECTION_OPTIONS;

  ngOnInit(): void {
    this.loadSurveys();
    this.loadSites();
  }

  private getDefaultForm() {
    return {
      locationName: '',
      siteId: '',
      startedAt: this.toLocalDateTimeString(new Date()),
      observersCount: null as number | null,
      durationMinutes: null as number | null,
      distanceMeters: null as number | null,
      areaSqMeters: null as number | null,
      tempF: null as number | null,
      windMph: null as number | null,
      windDirection: '' as WindDirection | '',
      weatherStatus: '',
      cloudCoverPct: null as number | null,
      habitatType: '',
      participantsFreeText: '',
      notes: '',
      lat: null as number | null,
      lng: null as number | null,
    };
  }

  loadSurveys(): void {
    this.loading = true;
    this.api.getSurveys(this.currentPage, this.pageSize).subscribe({
      next: (response) => {
        this.surveys = response.content;
        this.totalPages = response.totalPages;
        this.totalElements = response.totalElements;
        this.loading = false;
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to load surveys');
        this.loading = false;
      }
    });
  }

  loadSites(): void {
    this.loadingSites = true;
    this.api.getMySites().subscribe({
      next: (sites) => {
        this.availableSites = sites ?? [];
        this.loadingSites = false;
      },
      error: () => {
        this.availableSites = [];
        this.loadingSites = false;
      }
    });
  }

  openNewSurveyModal(): void {
    this.newSurvey = this.getDefaultForm();
    this.showNewSurveyModal = true;
  }

  closeNewSurveyModal(): void {
    if (this.submitting) return;
    this.showNewSurveyModal = false;
  }

  useCurrentLocation(): void {
    if (!navigator.geolocation) {
      this.toastService.warning('Geolocation is not available on this device');
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        this.newSurvey.lat = Math.round(pos.coords.latitude * 1e6) / 1e6;
        this.newSurvey.lng = Math.round(pos.coords.longitude * 1e6) / 1e6;
        this.toastService.success('Location captured');
      },
      () => {
        this.toastService.warning('Could not get your current location');
      },
      { timeout: 8000 }
    );
  }

  clearLocation(): void {
    this.newSurvey.lat = null;
    this.newSurvey.lng = null;
  }

  submitNewSurvey(): void {
    if (!this.newSurvey.startedAt) {
      this.toastService.warning('Please set a start date and time');
      return;
    }
    this.submitting = true;
    const clientUuid = this.generateUuid();

    const request: CreateSurveyRequest = {
      clientUuid,
      startedAt: new Date(this.newSurvey.startedAt).toISOString(),
      locationName: this.newSurvey.locationName || undefined,
      siteId: this.newSurvey.siteId || undefined,
      observersCount: this.newSurvey.observersCount ?? undefined,
      durationMinutes: this.newSurvey.durationMinutes ?? undefined,
      distanceMeters: this.newSurvey.distanceMeters ?? undefined,
      areaSqMeters: this.newSurvey.areaSqMeters ?? undefined,
      tempF: this.newSurvey.tempF ?? undefined,
      windMph: this.newSurvey.windMph ?? undefined,
      windDirection: (this.newSurvey.windDirection as WindDirection) || undefined,
      weatherStatus: this.newSurvey.weatherStatus || undefined,
      cloudCoverPct: this.newSurvey.cloudCoverPct ?? undefined,
      habitatType: this.newSurvey.habitatType || undefined,
      participantsFreeText: this.newSurvey.participantsFreeText || undefined,
      notes: this.newSurvey.notes || undefined,
      lat: this.newSurvey.lat ?? undefined,
      lng: this.newSurvey.lng ?? undefined,
    };

    this.api.createSurvey(request).subscribe({
      next: (survey) => {
        this.submitting = false;
        this.showNewSurveyModal = false;
        this.toastService.success('Survey started — record your observations!');
        this.router.navigate(['/surveys', survey.clientUuid]);
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to start survey');
        this.submitting = false;
      }
    });
  }

  closeSurvey(survey: Survey, event: Event): void {
    event.preventDefault();
    event.stopPropagation();
    if (!confirm('Close this survey? You will not be able to add more observations.')) return;
    this.api.closeSurvey(survey.clientUuid).subscribe({
      next: (updated) => {
        const index = this.surveys.findIndex(s => s.clientUuid === survey.clientUuid);
        if (index >= 0) this.surveys[index] = updated;
        this.toastService.success('Survey closed');
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to close survey');
      }
    });
  }

  getSurveyRouteId(survey: Survey): string {
    return survey.clientUuid;
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadSurveys();
    }
  }

  previousPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadSurveys();
    }
  }

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString('en-US', {
      weekday: 'short', year: 'numeric', month: 'short',
      day: 'numeric', hour: 'numeric', minute: '2-digit'
    });
  }

  private toLocalDateTimeString(date: Date): string {
    const pad = (n: number) => n.toString().padStart(2, '0');
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
  }

  private generateUuid(): string {
    return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
      const r = Math.random() * 16 | 0;
      const v = c === 'x' ? r : (r & 0x3 | 0x8);
      return v.toString(16);
    });
  }
}
