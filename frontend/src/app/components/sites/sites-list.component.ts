import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService, SiteDto, CreateSiteRequest, GroupDto } from '../../services/api.service';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-sites-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './sites-list.component.html',
  styleUrls: ['./sites-list.component.scss']
})
export class SitesListComponent implements OnInit {
  private api = inject(ApiService);
  private router = inject(Router);
  private toastService = inject(ToastService);

  loading = true;
  sites: SiteDto[] = [];

  // User's groups (needed to pick which group a new site belongs to)
  groups: GroupDto[] = [];
  loadingGroups = false;

  // Create Site Modal
  showCreateModal = false;
  creating = false;
  newSite: CreateSiteRequest & { groupId: string } = this.getDefaultNewSite();

  // Habitat type options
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

  ngOnInit(): void {
    this.loadSites();
    this.loadGroups();
  }

  private getDefaultNewSite(): CreateSiteRequest & { groupId: string } {
    return {
      groupId: '',
      name: '',
      description: '',
      county: '',
      habitatType: '',
      lat: null,
      lng: null,
      accessNotes: '',
      isActive: true,
    };
  }

  loadSites(): void {
    this.loading = true;
    this.api.getMySites().subscribe({
      next: (sites) => {
        const list = (sites ?? []).slice();
        list.sort((a, b) => {
          const ga = (a.groupName ?? '').toLowerCase();
          const gb = (b.groupName ?? '').toLowerCase();
          if (ga !== gb) return ga.localeCompare(gb);
          return a.name.toLowerCase().localeCompare(b.name.toLowerCase());
        });
        this.sites = list;
        this.loading = false;
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to load sites');
        this.loading = false;
      }
    });
  }

  loadGroups(): void {
    this.loadingGroups = true;
    this.api.getMyGroups().subscribe({
      next: (groups) => {
        this.groups = groups ?? [];
        this.loadingGroups = false;
      },
      error: () => {
        this.groups = [];
        this.loadingGroups = false;
      }
    });
  }

  // -------- Create --------

  openCreateModal(): void {
    this.newSite = this.getDefaultNewSite();
    // Pre-select first group if there's only one
    if (this.groups.length === 1) {
      this.newSite.groupId = this.groups[0].id;
    }
    this.showCreateModal = true;
  }

  closeCreateModal(): void {
    if (this.creating) return;
    this.showCreateModal = false;
  }

  useCurrentLocationForNew(): void {
    if (!navigator.geolocation) {
      this.toastService.warning('Geolocation not available');
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        this.newSite.lat = Math.round(pos.coords.latitude * 1e6) / 1e6;
        this.newSite.lng = Math.round(pos.coords.longitude * 1e6) / 1e6;
        this.toastService.success('Location captured');
      },
      () => this.toastService.warning('Could not get current location'),
      { timeout: 8000 }
    );
  }

  submitCreateSite(): void {
    if (!this.newSite.name.trim()) {
      this.toastService.warning('Site name is required');
      return;
    }
    if (!this.newSite.groupId) {
      this.toastService.warning('Please select a group for this site');
      return;
    }

    this.creating = true;
    const { groupId, ...siteRequest } = this.newSite;
    // Remove empty string fields
    const cleanRequest: CreateSiteRequest = {
      name: siteRequest.name.trim(),
      description: siteRequest.description?.trim() || undefined,
      county: siteRequest.county?.trim() || undefined,
      habitatType: siteRequest.habitatType?.trim() || undefined,
      lat: siteRequest.lat,
      lng: siteRequest.lng,
      accessNotes: siteRequest.accessNotes?.trim() || undefined,
      isActive: siteRequest.isActive,
    };

    this.api.createSite(groupId, cleanRequest).subscribe({
      next: (site) => {
        this.sites.unshift(site);
        this.toastService.success(`Site "${site.name}" created`);
        this.creating = false;
        this.showCreateModal = false;
        // Navigate to new site detail
        this.router.navigate(['/sites', site.id]);
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to create site');
        this.creating = false;
      }
    });
  }

  // -------- Navigation --------

  openSite(site: SiteDto): void {
    if (!site?.id) return;
    this.router.navigate(['/sites', site.id]);
  }

  // -------- Helpers --------

  trackById(_: number, site: SiteDto) { return site.id; }

  isActive(site: SiteDto): boolean { return site.isActive !== false; }
}
