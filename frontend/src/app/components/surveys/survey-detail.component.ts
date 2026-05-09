import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import {
  ApiService, Survey, Observation, Species, CreateObservationRequest, UpdateSurveyRequest,
  WEATHER_STATUS_OPTIONS, WIND_DIRECTION_OPTIONS, WindDirection
} from '../../services/api.service';
import { ToastService } from '../../services/toast.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-survey-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './survey-detail.component.html',
  styleUrls: ['./survey-detail.component.scss']
})
export class SurveyDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private apiService = inject(ApiService);
  private toastService = inject(ToastService);
  private authService = inject(AuthService);

  survey: Survey | null = null;
  observations: Observation[] = [];
  loading = true;
  surveyClientUuid = '';

  // Add observation modal
  showAddModal = false;
  addingObservation = false;

  // Species search
  speciesSearchQuery = '';
  speciesResults: Species[] = [];
  searchingSpecies = false;
  selectedSpecies: Species | null = null;

  // Observation form
  observationCount = 1;
  observationNotes = '';
  observationLifeStage = '';
  observationSex = '';
  observationBehavior = '';
  observationHostPlant = '';
  observationMicrohabitat = '';
  observationConfidence = '';

  // Edit survey modal
  showEditModal = false;
  saving = false;
  editForm: UpdateSurveyRequest & {
    startedAt?: string;
    windDirection?: WindDirection | '';
    weatherStatus?: string;
  } = {};

  readonly weatherStatusOptions = WEATHER_STATUS_OPTIONS;
  readonly windDirectionOptions = WIND_DIRECTION_OPTIONS;

  // Delete survey modal
  showDeleteModal = false;
  deletePassword = '';
  deleting = false;

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.surveyClientUuid = id;
      this.loadSurvey(id);
    } else {
      this.toastService.error('Survey ID not provided');
      this.loading = false;
    }
  }

  loadSurvey(clientUuid: string): void {
    this.loading = true;
    this.apiService.getSurvey(clientUuid).subscribe({
      next: (survey) => {
        this.survey = survey;
        this.loadObservations(clientUuid);
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to load survey');
        this.loading = false;
      }
    });
  }

  loadObservations(surveyClientUuid: string): void {
    this.apiService.getObservations(surveyClientUuid).subscribe({
      next: (observations) => {
        this.observations = observations;
        this.loading = false;
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to load observations');
        this.loading = false;
      }
    });
  }

  // ========== Add Observation ==========

  openAddModal(): void {
    if (!this.survey?.open) {
      this.toastService.warning('Cannot add observations to a closed survey');
      return;
    }
    this.showAddModal = true;
    this.resetAddForm();
  }

  closeAddModal(): void {
    this.showAddModal = false;
    this.resetAddForm();
  }

  resetAddForm(): void {
    this.speciesSearchQuery = '';
    this.speciesResults = [];
    this.selectedSpecies = null;
    this.observationCount = 1;
    this.observationNotes = '';
    this.observationLifeStage = '';
    this.observationSex = '';
    this.observationBehavior = '';
    this.observationHostPlant = '';
    this.observationMicrohabitat = '';
    this.observationConfidence = '';
  }

  searchSpecies(): void {
    if (this.speciesSearchQuery.length < 2) {
      this.speciesResults = [];
      return;
    }
    this.searchingSpecies = true;
    this.apiService.getSpecies({ q: this.speciesSearchQuery, size: 10 }).subscribe({
      next: (response) => {
        this.speciesResults = response.content;
        this.searchingSpecies = false;
      },
      error: () => {
        this.speciesResults = [];
        this.searchingSpecies = false;
      }
    });
  }

  selectSpecies(species: Species): void {
    this.selectedSpecies = species;
    this.speciesSearchQuery = species.commonName;
    this.speciesResults = [];
  }

  submitObservation(): void {
    if (!this.selectedSpecies || !this.survey) return;
    this.addingObservation = true;

    const request: CreateObservationRequest = {
      clientUuid: this.generateUuid(),
      speciesId: this.selectedSpecies.id,
      count: this.observationCount,
      notes: this.observationNotes || undefined,
      observedAt: new Date().toISOString(),
      lifeStage: this.observationLifeStage || undefined,
      sex: this.observationSex || undefined,
      behavior: this.observationBehavior || undefined,
      hostPlant: this.observationHostPlant || undefined,
      microhabitat: this.observationMicrohabitat || undefined,
      confidence: this.observationConfidence || undefined
    };

    this.apiService.createObservation(this.surveyClientUuid, request).subscribe({
      next: (observation) => {
        this.observations.unshift(observation);
        if (this.survey) {
          this.survey.observationCount = (this.survey.observationCount ?? 0) + 1;
        }
        this.addingObservation = false;
        this.closeAddModal();
        this.toastService.success(`${this.selectedSpecies?.commonName ?? 'Observation'} recorded`);
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to add observation');
        this.addingObservation = false;
      }
    });
  }

  // ========== Edit Survey ==========

  openEditModal(): void {
    if (!this.survey) return;
    this.editForm = {
      locationName: this.survey.locationName ?? '',
      notes: this.survey.notes ?? '',
      startedAt: this.survey.startedAt ? this.toLocalDateTimeString(new Date(this.survey.startedAt)) : '',
      observersCount: this.survey.observersCount,
      durationMinutes: this.survey.durationMinutes,
      distanceMeters: this.survey.distanceMeters,
      areaSqMeters: this.survey.areaSqMeters,
      tempF: this.survey.tempF,
      windMph: this.survey.windMph,
      windDirection: (this.survey.windDirection as WindDirection) ?? '',
      weatherStatus: this.survey.weatherStatus ?? '',
      cloudCoverPct: this.survey.cloudCoverPct,
      habitatType: this.survey.habitatType ?? '',
      participantsFreeText: this.survey.participantsFreeText ?? '',
    };
    this.showEditModal = true;
  }

  closeEditModal(): void {
    this.showEditModal = false;
  }

  saveEdit(): void {
    if (!this.survey) return;
    this.saving = true;

    const request: UpdateSurveyRequest = {
      locationName: (this.editForm.locationName as string) || undefined,
      notes: (this.editForm.notes as string) || undefined,
      observersCount: this.editForm.observersCount,
      durationMinutes: this.editForm.durationMinutes,
      distanceMeters: this.editForm.distanceMeters,
      areaSqMeters: this.editForm.areaSqMeters,
      tempF: this.editForm.tempF,
      windMph: this.editForm.windMph,
      windDirection: (this.editForm.windDirection as WindDirection) || undefined,
      weatherStatus: this.editForm.weatherStatus || undefined,
      cloudCoverPct: this.editForm.cloudCoverPct,
      habitatType: (this.editForm.habitatType as string) || undefined,
      participantsFreeText: (this.editForm.participantsFreeText as string) || undefined,
    };

    this.apiService.updateSurvey(this.surveyClientUuid, request).subscribe({
      next: (updated) => {
        this.survey = updated;
        this.saving = false;
        this.closeEditModal();
        this.toastService.success('Survey updated');
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to update survey');
        this.saving = false;
      }
    });
  }

  // ========== Close Survey ==========

  closeSurvey(): void {
    if (!this.survey) return;
    if (!confirm('Close this survey? You will not be able to add more observations.')) return;

    this.apiService.closeSurvey(this.surveyClientUuid).subscribe({
      next: (updated) => {
        this.survey = updated;
        this.toastService.success('Survey closed');
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to close survey');
      }
    });
  }

  // ========== Delete Survey (creator only, password required) ==========

  openDeleteModal(): void {
    this.deletePassword = '';
    this.showDeleteModal = true;
  }

  closeDeleteModal(): void {
    if (this.deleting) return;
    this.showDeleteModal = false;
    this.deletePassword = '';
  }

  confirmDelete(): void {
    if (!this.deletePassword.trim()) {
      this.toastService.warning('Please enter your password to confirm deletion');
      return;
    }
    const email = this.authService.currentUser()?.email;
    if (!email) {
      this.toastService.error('Unable to verify your identity');
      return;
    }

    this.deleting = true;
    // Verify password by re-authenticating
    this.authService.login({ email, password: this.deletePassword }).subscribe({
      next: () => {
        // Password verified — proceed with deletion
        this.apiService.deleteSurvey(this.surveyClientUuid).subscribe({
          next: () => {
            this.deleting = false;
            this.showDeleteModal = false;
            this.toastService.success('Survey permanently deleted');
            this.router.navigate(['/surveys']);
          },
          error: (err) => {
            this.toastService.error(err.message || 'Failed to delete survey');
            this.deleting = false;
          }
        });
      },
      error: () => {
        this.toastService.error('Incorrect password — deletion cancelled');
        this.deleting = false;
        this.deletePassword = '';
      }
    });
  }

  // ========== Delete Observation ==========

  deleteObservation(observation: Observation): void {
    if (!confirm('Delete this observation?')) return;
    this.apiService.deleteObservation(observation.id).subscribe({
      next: () => {
        this.observations = this.observations.filter(o => o.clientUuid !== observation.clientUuid);
        if (this.survey) {
          this.survey.observationCount = (this.survey.observationCount ?? 1) - 1;
        }
        this.toastService.success('Observation deleted');
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to delete observation');
      }
    });
  }

  // ========== Utilities ==========

  formatDate(dateString: string): string {
    return new Date(dateString).toLocaleDateString('en-US', {
      weekday: 'short', year: 'numeric', month: 'short',
      day: 'numeric', hour: 'numeric', minute: '2-digit'
    });
  }

  formatTime(dateString: string): string {
    return new Date(dateString).toLocaleTimeString('en-US', { hour: 'numeric', minute: '2-digit' });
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
