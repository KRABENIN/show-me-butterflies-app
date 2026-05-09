import { Component, OnInit, inject, signal } from '@angular/core';
import { ObservationMediaComponent } from '../shared/observation-media.component';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ApiService, Observation, UpdateObservationRequest } from '../../services/api.service';
import { ToastService } from '../../services/toast.service';
import { PhotoPicksService } from '../../services/photo-picks.service';

@Component({
  selector: 'app-observation-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, ObservationMediaComponent],
  templateUrl: './observation-detail.component.html',
  styleUrls: ['./observation-detail.component.scss']
})
export class ObservationDetailComponent implements OnInit {
  liveMediaCount = 0;

  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private api = inject(ApiService);
  private toast = inject(ToastService);
  private photoPicks = inject(PhotoPicksService); // ✅ add

  observation = signal<Observation | null>(null);
  loading = signal(true);
  error = signal<string | null>(null);
  deleting = signal(false);

  // Edit mode state
  editing = signal(false);
  saving = signal(false);
  editForm: UpdateObservationRequest = {};

  readonly lifeStageOptions = [
    { value: '', label: 'Not specified' },
    { value: 'EGG', label: '🥚 Egg' },
    { value: 'LARVA', label: '🐛 Larva/Caterpillar' },
    { value: 'PUPA', label: '🪺 Pupa/Chrysalis' },
    { value: 'ADULT', label: '🦋 Adult' },
    { value: 'UNKNOWN', label: '❓ Unknown' }
  ];

  readonly sexOptions = [
    { value: '', label: 'Not specified' },
    { value: 'MALE', label: '♂ Male' },
    { value: 'FEMALE', label: '♀ Female' },
    { value: 'UNKNOWN', label: 'Unknown' }
  ];

  readonly confidenceOptions = [
    { value: '', label: 'Not specified' },
    { value: 'HIGH', label: '✓ High' },
    { value: 'MEDIUM', label: '~ Medium' },
    { value: 'LOW', label: '? Low' }
  ];

  // ✅ add: cover photo for this detail page (speciesId-based)
  coverUrl(): string | null {
    const obs = this.observation();
    if (!obs?.speciesId) return null;
    const url = this.photoPicks.coverUrl(obs.speciesId);
    return url && url.trim().length > 0 ? url : null;
  }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadObservation(id);
    } else {
      this.error.set('Observation ID not provided');
      this.loading.set(false);
    }
  }

  loadObservation(id: string): void {
    this.loading.set(true);
    this.error.set(null);

    this.api.getObservation(id).subscribe({
      next: (obs) => {
        this.observation.set(obs);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load observation');
        this.loading.set(false);
      }
    });
  }

  startEdit(): void {
    const obs = this.observation();
    if (!obs) return;
    this.editForm = {
      count: obs.count,
      notes: obs.notes ?? '',
      lifeStage: obs.lifeStage ?? '',
      sex: obs.sex ?? '',
      behavior: obs.behavior ?? '',
      hostPlant: obs.hostPlant ?? '',
      microhabitat: obs.microhabitat ?? '',
      confidence: obs.confidence ?? ''
    };
    this.editing.set(true);
  }

  cancelEdit(): void {
    this.editing.set(false);
  }

  saveEdit(): void {
    const obs = this.observation();
    if (!obs) return;

    this.saving.set(true);

    // Strip empty strings → undefined so backend treats them as "no change"
    const request: UpdateObservationRequest = {
      count: this.editForm.count,
      notes: this.editForm.notes || undefined,
      lifeStage: this.editForm.lifeStage || undefined,
      sex: this.editForm.sex || undefined,
      behavior: this.editForm.behavior || undefined,
      hostPlant: this.editForm.hostPlant || undefined,
      microhabitat: this.editForm.microhabitat || undefined,
      confidence: this.editForm.confidence || undefined
    };

    this.api.updateObservation(obs.id, request).subscribe({
      next: (updated) => {
        this.observation.set(updated);
        this.editing.set(false);
        this.saving.set(false);
        this.toast.success('Observation updated');
      },
      error: (err) => {
        this.toast.error(err.message || 'Failed to update observation');
        this.saving.set(false);
      }
    });
  }

  deleteObservation(): void {
    const obs = this.observation();
    if (!obs) return;

    if (!confirm(`Delete observation of ${obs.speciesCommonName}? This cannot be undone.`)) {
      return;
    }

    this.deleting.set(true);

    this.api.deleteObservation(obs.id).subscribe({
      next: () => {
        this.toast.success('Observation deleted');
        this.router.navigate(['/observations']);
      },
      error: (err) => {
        this.toast.error(err.message || 'Failed to delete observation');
        this.deleting.set(false);
      }
    });
  }

  formatDate(dateString: string | undefined): string {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      weekday: 'long',
      year: 'numeric',
      month: 'long',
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

  getLifeStageLabel(stage?: string | null): string {
    if (!stage) return 'Not specified';
    const labels: Record<string, string> = {
      'EGG': '🥚 Egg',
      'LARVA': '🐛 Larva/Caterpillar',
      'PUPA': '🪺 Pupa/Chrysalis',
      'ADULT': '🦋 Adult',
      'UNKNOWN': '❓ Unknown'
    };
    return labels[stage] || stage;
  }

  getSexLabel(sex: string | undefined): string {
    if (!sex) return 'Not specified';
    const labels: Record<string, string> = {
      'MALE': '♂ Male',
      'FEMALE': '♀ Female',
      'UNKNOWN': 'Unknown'
    };
    return labels[sex] || sex;
  }

  getConfidenceLabel(confidence?: string | null): string {
    if (!confidence) return 'Not specified';
    const labels: Record<string, string> = {
      'HIGH': '✓ High confidence',
      'MEDIUM': '~ Medium confidence',
      'LOW': '? Low confidence'
    };
    return labels[confidence] || confidence;
  }

  getConfidenceBadgeClass(confidence?: string | null): string {
    if (!confidence) return 'bg-secondary';
    const classes: Record<string, string> = {
      'HIGH': 'bg-success',
      'MEDIUM': 'bg-warning text-dark',
      'LOW': 'bg-danger'
    };
    return classes[confidence] || 'bg-secondary';
  }

  getVerificationBadgeClass(status?: string | null): string {
    if (!status) return 'bg-secondary';
    const classes: Record<string, string> = {
      'VERIFIED': 'bg-success',
      'REJECTED': 'bg-danger',
      'NEEDS_INFO': 'bg-warning text-dark',
      'UNREVIEWED': 'bg-secondary'
    };
    return classes[status] || 'bg-secondary';
  }
}
