import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { ApiService, SiteDto, UpdateSiteRequest } from '../../services/api.service';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-site-detail',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './site-detail.component.html',
  styleUrls: ['./site-detail.component.scss']
})
export class SiteDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private api = inject(ApiService);
  private toastService = inject(ToastService);

  loading = true;
  site: SiteDto | null = null;

  // Edit modal
  showEditModal = false;
  saving = false;
  editForm: UpdateSiteRequest & { latStr?: string; lngStr?: string } = {};

  readonly habitatTypes = [
    'Tallgrass prairie',
    'Mixed-grass prairie',
    'Woodland edge',
    'Deciduous forest',
    'Wetland margin',
    'Floodplain',
    'Glades / barrens',
    'Old field / meadow',
    'Roadside / disturbed',
    'Agricultural margin',
    'Urban / suburban park',
    'Other'
  ];

  // Delete modal
  showDeleteModal = false;
  deleting = false;
  deleteConfirmName = '';

  ngOnInit(): void {
    const siteId = this.route.snapshot.paramMap.get('id');
    if (!siteId) {
      this.toastService.error('Missing site id');
      this.loading = false;
      return;
    }
    this.api.getSite(siteId).subscribe({
      next: (site) => {
        this.site = site;
        this.loading = false;
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to load site');
        this.loading = false;
      }
    });
  }

  // -------- Edit --------

  openEditModal(): void {
    if (!this.site) return;
    this.editForm = {
      name: this.site.name,
      description: this.site.description ?? '',
      county: this.site.county ?? '',
      habitatType: this.site.habitatType ?? '',
      lat: this.site.lat,
      lng: this.site.lng,
      accessNotes: this.site.accessNotes ?? '',
      isActive: this.site.isActive,
    };
    this.showEditModal = true;
  }

  closeEditModal(): void {
    if (this.saving) return;
    this.showEditModal = false;
  }

  useCurrentLocationForEdit(): void {
    if (!navigator.geolocation) {
      this.toastService.warning('Geolocation not available');
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        this.editForm.lat = Math.round(pos.coords.latitude * 1e6) / 1e6;
        this.editForm.lng = Math.round(pos.coords.longitude * 1e6) / 1e6;
        this.toastService.success('Location captured');
      },
      () => this.toastService.warning('Could not get current location'),
      { timeout: 8000 }
    );
  }

  saveEdit(): void {
    if (!this.site) return;
    if (!this.editForm.name?.trim()) {
      this.toastService.warning('Site name is required');
      return;
    }
    this.saving = true;

    const request: UpdateSiteRequest = {
      name: this.editForm.name?.trim(),
      description: this.editForm.description?.trim() || null,
      county: this.editForm.county?.trim() || null,
      habitatType: this.editForm.habitatType?.trim() || null,
      lat: this.editForm.lat,
      lng: this.editForm.lng,
      accessNotes: this.editForm.accessNotes?.trim() || null,
      isActive: this.editForm.isActive,
    };

    this.api.updateSite(this.site.id, request).subscribe({
      next: (updated) => {
        this.site = updated;
        this.saving = false;
        this.showEditModal = false;
        this.toastService.success('Site updated');
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to update site');
        this.saving = false;
      }
    });
  }

  // -------- Delete --------

  openDeleteModal(): void {
    this.deleteConfirmName = '';
    this.showDeleteModal = true;
  }

  closeDeleteModal(): void {
    if (this.deleting) return;
    this.showDeleteModal = false;
    this.deleteConfirmName = '';
  }

  confirmDelete(): void {
    if (!this.site) return;
    if (this.deleteConfirmName.trim().toLowerCase() !== this.site.name.trim().toLowerCase()) {
      this.toastService.warning('Site name does not match — deletion cancelled');
      return;
    }
    this.deleting = true;
    this.api.deleteSite(this.site.id).subscribe({
      next: () => {
        this.toastService.success(`Site "${this.site!.name}" deleted`);
        this.router.navigate(['/sites']);
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to delete site');
        this.deleting = false;
      }
    });
  }

  // -------- Helpers --------

  formatDate(ds: string | null | undefined): string {
    if (!ds) return '';
    return new Date(ds).toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' });
  }
}
