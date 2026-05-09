import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpEvent, HttpEventType, HttpProgressEvent, HttpResponse } from '@angular/common/http';
import { Observable, from, of } from 'rxjs';
import { map, switchMap, catchError } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { OfflineDbService } from './offline-db.service';

export interface MediaDto {
  id: string;
  clientUuid: string;
  observationId: string;
  fileName: string;
  originalName: string;
  mimeType: string;
  sizeBytes: number;
  url: string;
  createdAt: string;
  createdByUserId: string;
}

export interface PendingMediaUpload {
  clientUuid: string;
  observationId: string;
  observationClientUuid: string; // To map offline observation
  /** Raw image bytes. ArrayBuffer avoids IndexedDB Blob-storage errors on Safari/private mode. */
  data: ArrayBuffer;
  fileName: string;
  mimeType: string;
  createdAt: string;
  status: 'pending' | 'uploading' | 'failed';
  retryCount: number;
}

@Injectable({
  providedIn: 'root'
})
export class MediaService {
  private http = inject(HttpClient);
  private offlineDb = inject(OfflineDbService);
  private baseUrl = environment.apiBaseUrl;

  /** Safely join apiBaseUrl + relative paths while avoiding '/api/api' double-prefix. */
  private joinApiUrl(path: string): string {
    if (!path) return this.baseUrl;
    if (path.startsWith('http')) return path;
    const base = (this.baseUrl || '').replace(/\/$/, '');
    let p = path.startsWith('/') ? path : `/${path}`;
    if (base.endsWith('/api') && p.startsWith('/api/')) p = p.substring(4);
    return `${base}${p}`;
  }

  /**
   * Upload media to server.
   */
  uploadMedia(observationId: string, clientUuid: string, file: File): Observable<MediaDto> {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('clientUuid', clientUuid);

    return this.http.post<MediaDto>(
      `${this.baseUrl}/observations/${observationId}/media`,
      formData
    );
  }

  /**
   * Upload with progress tracking.
   */
  uploadMediaWithProgress(observationId: string, clientUuid: string, file: File): Observable<{ progress: number; media?: MediaDto }> {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('clientUuid', clientUuid);

    return this.http.post<MediaDto>(
      `${this.baseUrl}/observations/${observationId}/media`,
      formData,
      {
        reportProgress: true,
        observe: 'events'
      }
    ).pipe(
      map(event => {
        if (event.type === HttpEventType.UploadProgress) {
          const progress = event.total ? Math.round(100 * event.loaded / event.total) : 0;
          return { progress };
        } else if (event.type === HttpEventType.Response) {
          return { progress: 100, media: event.body as MediaDto };
        }
        return { progress: 0 };
      })
    );
  }

  /**
   * Get all media for an observation.
   */
  getObservationMedia(observationId: string): Observable<MediaDto[]> {
    return this.http.get<MediaDto[]>(`${this.baseUrl}/observations/${observationId}/media`);
  }

  /**
   * Delete media.
   */
  deleteMedia(mediaId: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/media/${mediaId}`);
  }

  /**
   * Queue media for offline upload.
   */
  async queueOfflineUpload(
    observationId: string,
    observationClientUuid: string,
    file: File
  ): Promise<PendingMediaUpload> {
    const clientUuid = crypto.randomUUID();
    // Store as ArrayBuffer — Blob objects cannot be persisted in IndexedDB on Safari / private mode.
    const data = await file.arrayBuffer();

    const pending: PendingMediaUpload = {
      clientUuid,
      observationId,
      observationClientUuid,
      data,
      fileName: file.name,
      mimeType: file.type,
      createdAt: new Date().toISOString(),
      status: 'pending',
      retryCount: 0
    };

    await this.offlineDb.savePendingMedia(pending);
    return pending;
  }

  /**
   * Get pending media uploads.
   */
  getPendingUploads(): Observable<PendingMediaUpload[]> {
    return from(this.offlineDb.getPendingMedia());
  }

  /**
   * Process pending uploads when online.
   */
  async processPendingUploads(): Promise<void> {
    const pending = await this.offlineDb.getPendingMedia();
    
    for (const item of pending) {
      if (item.status === 'uploading') continue;

      try {
        // Update status
        item.status = 'uploading';
        await this.offlineDb.savePendingMedia(item);

        // Get the server observation ID (may need to map from clientUuid)
        let observationId = item.observationId;
        if (!observationId || observationId.startsWith('local-')) {
          // Try to find server ID from synced observation
          const serverObs = await this.offlineDb.getObservationByClientUuid(item.observationClientUuid);
          if (serverObs?.serverId) {
            observationId = serverObs.serverId;
          } else {
            // Observation not synced yet, skip
            item.status = 'pending';
            await this.offlineDb.savePendingMedia(item);
            continue;
          }
        }

        // Reconstruct Blob from stored ArrayBuffer, then wrap in File for upload.
        const blob = new Blob([item.data], { type: item.mimeType });
        const file = new File([blob], item.fileName, { type: item.mimeType });

        // Upload
        await this.uploadMedia(observationId, item.clientUuid, file).toPromise();

        // Success - remove from pending
        await this.offlineDb.removePendingMedia(item.clientUuid);
        console.log('Media uploaded:', item.clientUuid);

      } catch (error) {
        console.error('Failed to upload media:', item.clientUuid, error);
        item.status = 'failed';
        item.retryCount++;
        await this.offlineDb.savePendingMedia(item);
      }
    }
  }

  /**
   * Get full URL for media file.
   */
  getMediaUrl(media: MediaDto): string {
    return this.joinApiUrl(media.url);
  }

  /** Fetch media as a Blob using HttpClient so auth headers/interceptors apply. */
  getMediaBlob(media: MediaDto) {
    const url = this.getMediaUrl(media);
    return this.http.get(url, { responseType: 'blob' });
  }
}
