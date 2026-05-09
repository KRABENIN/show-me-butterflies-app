import { OnDestroy, Component, Input, Output, EventEmitter, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { firstValueFrom } from 'rxjs';
import { MediaService, MediaDto } from '../../services/media.service';
import { SyncService } from '../../services/sync.service';
import { OfflineDbService, PendingMedia, CachedMedia } from '../../services/offline-db.service';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-observation-media',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './observation-media.component.html',
  styleUrls: ['./observation-media.component.scss']
})
export class ObservationMediaComponent implements OnInit, OnChanges, OnDestroy {
  @Input() observationId!: string;          // Server ID (may be empty for local-only)
  @Input() observationClientUuid!: string;  // Client UUID (always present)
  @Input() canUpload: boolean = true;       // Whether uploads are allowed
  @Output() mediaCountChange = new EventEmitter<number>();

  // Media lists
  serverMedia: MediaDto[] = [];
  pendingMedia: PendingMedia[] = [];
  cachedMedia: CachedMedia[] = [];

  // UI state
  loading = false;
  uploading = false;
  error: string | null = null;

  // Lightbox
  selectedMedia: { url: string; type: 'server' | 'pending' | 'cached' } | null = null;
  selectedIndex = 0;

  private baseUrl = environment.apiBaseUrl;

  // Auth-safe display URLs (Blob URLs created via HttpClient)
  private serverBlobUrlById = new Map<string, string>();
  private revokeServerBlobUrls(): void {
    for (const url of this.serverBlobUrlById.values()) {
      try { URL.revokeObjectURL(url); } catch {}
    }
    this.serverBlobUrlById.clear();
  }

  constructor(
    private mediaService: MediaService,
    private syncService: SyncService,
    private offlineDb: OfflineDbService
  ) {}

  ngOnInit(): void {
    this.loadMedia();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['observationId'] || changes['observationClientUuid']) {
      this.loadMedia();
    }
  }

  ngOnDestroy(): void {
    this.revokeServerBlobUrls();
  }

  private emitMediaCount(): void {
    this.mediaCountChange.emit(this.allMedia.length);
  }


  async loadMedia(): Promise<void> {
    this.loading = true;
    this.error = null;

    // reset any previously created blob URLs
    this.revokeServerBlobUrls();

    try {
      // Always load pending media from IndexedDB
      this.pendingMedia = await this.offlineDb.getPendingMediaForObservation(this.observationClientUuid);

      // Load cached media from IndexedDB
      if (this.observationId) {
        this.cachedMedia = await this.offlineDb.getCachedMediaForObservation(this.observationId);
      }

      // Try to load from server if online and we have a server ID
      if (navigator.onLine && this.observationId) {
        this.mediaService.getObservationMedia(this.observationId).subscribe({
          next: (media) => {
            this.serverMedia = media;
            // Preload protected media via HttpClient -> Blob URLs (avoids 401 on <img src>)
            (media ?? []).forEach(m => {
              if (!m?.id) return;
              this.mediaService.getMediaBlob(m).subscribe({
                next: (blob: Blob) => {
                  const url = URL.createObjectURL(blob);
                  this.serverBlobUrlById.set(m.id, url);
                  this.serverMedia = [...this.serverMedia];
                  this.emitMediaCount();
                },
                error: (err: any) => console.warn('Failed to fetch media blob for display:', err)
              });
            });
            // Cache for offline
            media.forEach(m => {
              this.offlineDb.cacheMedia({
                id: m.id,
                observationId: this.observationId,
                url: m.url,
                mimeType: m.mimeType
              });
            });
            this.loading = false;
            this.emitMediaCount();
          },
          error: (err) => {
            console.warn('Failed to load media from server:', err);
            // Fall back to cached
            this.loading = false;
            this.emitMediaCount();
          }
        });
      } else {
        this.loading = false;
      }
    } catch (e) {
      console.error('Failed to load media:', e);
      this.loading = false;
    }
  }

  // ========== Upload ==========

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;

    this.uploadFiles(Array.from(input.files));
    input.value = ''; // Reset for next selection
  }

  async uploadFiles(files: File[]): Promise<void> {
    this.error = null;

    // Max 6 photos per observation (user uploads)
    const existingCount = (this.serverMedia?.length ?? 0) + (this.pendingMedia?.length ?? 0);
    if (existingCount >= 6) {
      this.error = 'Max 6 photos per observation.';
      return;
    }

    for (const file of files) {
      // Validate file type
      if (!file.type.startsWith('image/')) {
        this.error = `${file.name} is not an image file`;
        continue;
      }

      // Validate file size (10MB max)
      if (file.size > 10 * 1024 * 1024) {
        this.error = `${file.name} is too large (max 10MB)`;
        continue;
      }

      try {
        this.uploading = true;

        // Queue for upload (works offline and online)
        await this.syncService.queueMediaUpload(
          this.observationId || '',
          this.observationClientUuid,
          file
        );

        // Refresh pending media list
        this.pendingMedia = await this.offlineDb.getPendingMediaForObservation(this.observationClientUuid);
        this.emitMediaCount();
        this.emitMediaCount();
        
      } catch (e: any) {
        this.error = e.message || 'Failed to add photo';
      }
    }

    this.uploading = false;
  }

  // ========== Media Display Helpers ==========

  getMediaUrl(media: MediaDto): string {
    const blobUrl = media?.id ? this.serverBlobUrlById.get(media.id) : null;
    if (blobUrl) return blobUrl;
    if (media.url.startsWith('http')) {
      return media.url;
    }
    const base = (this.baseUrl || '').replace(/\/$/, '');
    const p0 = media.url.startsWith('/') ? media.url : `/${media.url}`;
    const p = (base.endsWith('/api') && p0.startsWith('/api/')) ? p0.substring(4) : p0;
    return `${base}${p}`;
  }

  getCachedMediaUrl(media: CachedMedia): string {
    // Cached media may have raw bytes stored as ArrayBuffer.
    // If we have the data, reconstruct a Blob URL so the image displays offline
    // (avoids handing a protected API URL to <img src>, which would 401).
    if (media.data) {
      const blob = new Blob([media.data], { type: media.mimeType });
      return URL.createObjectURL(blob);
    }
    if (media.url.startsWith('http')) {
      return media.url;
    }
    return '';
  }

  getPendingMediaUrl(media: PendingMedia): string {
    // data is stored as ArrayBuffer; reconstruct Blob for display.
    const blob = new Blob([media.data], { type: media.mimeType });
    return URL.createObjectURL(blob);
  }

  get allMedia(): Array<{ url: string; type: 'server' | 'pending' | 'cached'; id?: string; status?: string }> {
    const result: Array<{ url: string; type: 'server' | 'pending' | 'cached'; id?: string; status?: string }> = [];

    // Server media first (synced)
    // IMPORTANT: never hand protected API URLs to <img src> (it will 401 due to missing Authorization header).
    // Only show server images once we have a blob: URL created via HttpClient.
    this.serverMedia.forEach(m => {
      const blobUrl = m?.id ? this.serverBlobUrlById.get(m.id) : null;
      if (!blobUrl) return;

      result.push({
        url: blobUrl,
        type: 'server',
        id: m.id
      });
    });

    // Cached media (if not already in server list)
    const serverIds = new Set(this.serverMedia.map(m => m.id));
    this.cachedMedia.forEach(m => {
      if (!serverIds.has(m.id)) {
        result.push({
          url: this.getCachedMediaUrl(m),
          type: 'cached',
          id: m.id
        });
      }
    });

    // Pending media last
    this.pendingMedia.forEach(m => {
      result.push({
        url: this.getPendingMediaUrl(m),
        type: 'pending',
        id: m.clientUuid,
        status: m.status
      });
    });

    return result;
  }

  // ========== Lightbox ==========

  openLightbox(media: { url: string; type: 'server' | 'pending' | 'cached' }, index: number): void {
    this.selectedMedia = media;
    this.selectedIndex = index;
  }

  closeLightbox(): void {
    this.selectedMedia = null;
  }

  prevMedia(): void {
    if (this.selectedIndex > 0) {
      this.selectedIndex--;
      this.selectedMedia = this.allMedia[this.selectedIndex];
    }
  }

  nextMedia(): void {
    if (this.selectedIndex < this.allMedia.length - 1) {
      this.selectedIndex++;
      this.selectedMedia = this.allMedia[this.selectedIndex];
    }
  }

  // ========== Delete ==========

  async deleteMedia(media: { url: string; type: 'server' | 'pending' | 'cached'; id?: string }): Promise<void> {
    if (!confirm('Delete this photo?')) return;

    try {
      if (media.type === 'pending' && media.id) {
        // Remove from pending queue
        await this.offlineDb.removePendingMediaAndQueueItem(media.id);
        this.pendingMedia = await this.offlineDb.getPendingMediaForObservation(this.observationClientUuid);

      } else if (media.type === 'cached' && media.id) {
        // Remove local cached copy (fixes “dead thumbnails” / orphaned cache)
        await this.offlineDb.removeCachedMedia(media.id);

        // Refresh cached list for this observation (so UI updates immediately)
        if (this.observationId) {
          this.cachedMedia = await this.offlineDb.getCachedMediaForObservation(this.observationId);
        }

      } else if (media.type === 'server' && media.id) {
        // Delete from server
        await firstValueFrom(this.mediaService.deleteMedia(media.id));
        this.serverMedia = this.serverMedia.filter(m => m.id !== media.id);

        // Remove any blob url + cached UI remnants
        const blobUrl = this.serverBlobUrlById.get(media.id);
        if (blobUrl) {
          try { URL.revokeObjectURL(blobUrl); } catch {}
          this.serverBlobUrlById.delete(media.id);
        }
        this.cachedMedia = this.cachedMedia.filter(m => m.id !== media.id);
        this.emitMediaCount();
      }
      
      this.closeLightbox();
    } catch (e: any) {
      this.error = e.message || 'Failed to delete photo';
    }
  }
}
