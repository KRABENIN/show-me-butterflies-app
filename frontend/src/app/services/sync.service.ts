import { Injectable, signal, computed, OnDestroy } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Subject } from 'rxjs';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../environments/environment';
import { OfflineDbService, SyncQueueItem, LocalSurvey, LocalObservation } from './offline-db.service';
import { compressImage, formatBytes } from './image-utils';

export interface SyncStatus {
  isOnline: boolean;
  pendingCount: number;
  isSyncing: boolean;
  lastSyncAt: string | null;
  lastError: string | null;
}

export interface ToastMessage {
  message: string;
  type: 'success' | 'error' | 'info';
}

@Injectable({
  providedIn: 'root'
})
export class SyncService implements OnDestroy {
  private readonly baseUrl = environment.apiBaseUrl;

  // Reactive state
  private isOnlineSignal = signal<boolean>(navigator.onLine);
  private pendingCountSignal = signal<number>(0);
  private isSyncingSignal = signal<boolean>(false);
  private lastSyncAtSignal = signal<string | null>(null);
  private lastErrorSignal = signal<string | null>(null);

  // Public computed values
  isOnline = computed(() => this.isOnlineSignal());
  pendingCount = computed(() => this.pendingCountSignal());
  isSyncing = computed(() => this.isSyncingSignal());
  lastSyncAt = computed(() => this.lastSyncAtSignal());
  lastError = computed(() => this.lastErrorSignal());

  status = computed<SyncStatus>(() => ({
    isOnline: this.isOnlineSignal(),
    pendingCount: this.pendingCountSignal(),
    isSyncing: this.isSyncingSignal(),
    lastSyncAt: this.lastSyncAtSignal(),
    lastError: this.lastErrorSignal()
  }));

  // Toast notifications using Subject (more reliable than callback)
  private toastSubject = new Subject<ToastMessage>();
  toast$ = this.toastSubject.asObservable();

  // Event handlers
  private onlineHandler = () => this.handleOnline();
  private offlineHandler = () => this.handleOffline();

  constructor(
    private http: HttpClient,
    private offlineDb: OfflineDbService
  ) {
    this.init();
  }

  private async init() {
    // Listen for online/offline events
    window.addEventListener('online', this.onlineHandler);
    window.addEventListener('offline', this.offlineHandler);

    // Update initial pending count
    await this.updatePendingCount();

    // If online, try to sync after a short delay
    if (navigator.onLine) {
      setTimeout(() => this.syncAll(), 1000);
    }
  }

  ngOnDestroy() {
    window.removeEventListener('online', this.onlineHandler);
    window.removeEventListener('offline', this.offlineHandler);
  }

  private showToast(message: string, type: 'success' | 'error' | 'info') {
    this.toastSubject.next({ message, type });
  }

  private handleOnline() {
    this.isOnlineSignal.set(true);
    this.showToast('Back online! Syncing...', 'info');
    this.syncAll();
  }

  private handleOffline() {
    this.isOnlineSignal.set(false);
    this.showToast('You are offline. Changes will sync when reconnected.', 'info');
  }

  async updatePendingCount() {
    const count = await this.offlineDb.getPendingCount();
    this.pendingCountSignal.set(count);
  }

  // ========== Queue Management ==========

  async queueSurveyCreate(survey: LocalSurvey): Promise<void> {
    await this.offlineDb.addToSyncQueue({
      type: 'survey',
      action: 'create',
      clientUuid: survey.clientUuid,
      payload: {
        clientUuid: survey.clientUuid,
        startedAt: survey.startedAt,
        lat: survey.lat,
        lng: survey.lng,
        locationName: survey.locationName,
        siteId: survey.siteId,
        projectId: survey.projectId,
        notes: survey.notes
      },
      status: 'pending',
      retryCount: 0,
      createdAt: new Date().toISOString()
    });
    await this.updatePendingCount();
    
    // Try to sync immediately if online
    if (navigator.onLine) {
      this.syncAll();
    }
  }

  async queueSurveyUpdate(survey: LocalSurvey): Promise<void> {
    await this.offlineDb.addToSyncQueue({
      type: 'survey',
      action: 'update',
      clientUuid: survey.clientUuid,
      serverId: survey.id,
      payload: {
        lat: survey.lat,
        lng: survey.lng,
        siteId: survey.siteId,
        locationName: survey.locationName,
        notes: survey.notes
      },
      status: 'pending',
      retryCount: 0,
      createdAt: new Date().toISOString()
    });
    await this.updatePendingCount();
    
    if (navigator.onLine) {
      this.syncAll();
    }
  }

  async queueSurveyClose(survey: LocalSurvey): Promise<void> {
    await this.offlineDb.addToSyncQueue({
      type: 'survey',
      action: 'close',
      clientUuid: survey.clientUuid,
      serverId: survey.id,
      payload: {},
      status: 'pending',
      retryCount: 0,
      createdAt: new Date().toISOString()
    });
    await this.updatePendingCount();
    
    if (navigator.onLine) {
      this.syncAll();
    }
  }

  async queueObservationCreate(observation: LocalObservation, surveyServerId: string): Promise<void> {
    await this.offlineDb.addToSyncQueue({
      type: 'observation',
      action: 'create',
      clientUuid: observation.clientUuid,
      payload: {
        surveyId: surveyServerId,
        clientUuid: observation.clientUuid,
        speciesId: observation.speciesId,
        count: observation.count,
        notes: observation.notes,
        observedAt: observation.observedAt
      },
      status: 'pending',
      retryCount: 0,
      createdAt: new Date().toISOString()
    });
    await this.updatePendingCount();
    
    if (navigator.onLine) {
      this.syncAll();
    }
  }

  async queueObservationDelete(observation: LocalObservation): Promise<void> {
    if (!observation.id) {
      // Not synced yet, just remove from local
      await this.offlineDb.deleteObservation(observation.clientUuid);
      return;
    }

    await this.offlineDb.addToSyncQueue({
      type: 'observation',
      action: 'delete',
      clientUuid: observation.clientUuid,
      serverId: observation.id,
      payload: {},
      status: 'pending',
      retryCount: 0,
      createdAt: new Date().toISOString()
    });
    await this.updatePendingCount();
    
    if (navigator.onLine) {
      this.syncAll();
    }
  }

  // ========== Sync Logic ==========

  async syncAll(): Promise<void> {
    if (!navigator.onLine) {
      return;
    }

    if (this.isSyncingSignal()) {
      return; // Already syncing
    }

    this.isSyncingSignal.set(true);
    this.lastErrorSignal.set(null);

    try {
      // Get pending items
      const pendingItems = await this.offlineDb.getPendingQueueItems();
      const failedItems = await this.offlineDb.getFailedQueueItems();
      const allItems = [
        ...pendingItems, 
        ...failedItems.filter((f: SyncQueueItem) => f.retryCount < 3)
      ];

      if (allItems.length === 0) {
        this.isSyncingSignal.set(false);
        return;
      }

      let successCount = 0;
      let failCount = 0;

      for (const item of allItems) {
        try {
          await this.processQueueItem(item);
          await this.offlineDb.removeFromQueue(item.id!);
          successCount++;
        } catch (error: any) {
          failCount++;
          item.status = 'failed';
          item.error = error.message || 'Unknown error';
          item.retryCount++;
          item.lastAttempt = new Date().toISOString();
          await this.offlineDb.updateQueueItem(item);
          console.error('Sync failed for item:', item, error);
        }
      }

      await this.updatePendingCount();
      this.lastSyncAtSignal.set(new Date().toISOString());

      if (successCount > 0) {
        this.showToast(`Synced ${successCount} item${successCount > 1 ? 's' : ''}`, 'success');
      }
      if (failCount > 0) {
        this.showToast(`${failCount} item${failCount > 1 ? 's' : ''} failed to sync`, 'error');
      }

    } catch (error: any) {
      this.lastErrorSignal.set(error.message || 'Sync failed');
      this.showToast('Sync failed: ' + (error.message || 'Unknown error'), 'error');
    } finally {
      this.isSyncingSignal.set(false);
    }
  }

  private async processQueueItem(item: SyncQueueItem): Promise<void> {
    switch (item.type) {
      case 'survey':
        await this.processSurveyItem(item);
        break;
      case 'observation':
        await this.processObservationItem(item);
        break;
      case 'media':
        await this.processMediaItem(item);
        break;
    }
  }

  private async processSurveyItem(item: SyncQueueItem): Promise<void> {
    switch (item.action) {
      case 'create': {
        const response = await firstValueFrom(
          this.http.post<any>(`${this.baseUrl}/surveys`, item.payload)
        );
        // Update local with server ID
        await this.offlineDb.updateSurveyServerId(item.clientUuid, response.id);
        break;
      }
      case 'update': {
        if (!item.serverId) {
          throw new Error('Cannot update survey without server ID');
        }
        await firstValueFrom(
          this.http.put(`${this.baseUrl}/surveys/${item.serverId}`, item.payload)
        );
        break;
      }
      case 'close': {
        if (!item.serverId) {
          throw new Error('Cannot close survey without server ID');
        }
        await firstValueFrom(
          this.http.post(`${this.baseUrl}/surveys/${item.serverId}/close`, {})
        );
        break;
      }
    }
  }

  private async processObservationItem(item: SyncQueueItem): Promise<void> {
    switch (item.action) {
      case 'create': {
        const surveyId = item.payload.surveyId;
        if (!surveyId) {
          throw new Error('Cannot create observation without survey ID');
        }
        const response = await firstValueFrom(
          this.http.post<any>(`${this.baseUrl}/surveys/${surveyId}/observations`, item.payload)
        );
        // Update local with server ID
        await this.offlineDb.updateObservationServerId(item.clientUuid, response.id);
        break;
      }
      case 'delete': {
        if (!item.serverId) {
          throw new Error('Cannot delete observation without server ID');
        }
        await firstValueFrom(
          this.http.delete(`${this.baseUrl}/observations/${item.serverId}`)
        );
        await this.offlineDb.deleteObservation(item.clientUuid);
        break;
      }
    }
  }

  private async processMediaItem(item: SyncQueueItem): Promise<void> {
    switch (item.action) {
      case 'create': {
        // Get the pending media
        const pendingMedia = await this.offlineDb.getPendingMedia();
        const media = pendingMedia.find(m => m.clientUuid === item.clientUuid);
        
        if (!media) {
          console.warn('Pending media not found for:', item.clientUuid);
          return; // Already uploaded or deleted
        }

        // Get the server observation ID
        let observationId = media.observationId;
        if (!observationId || observationId.startsWith('local-')) {
          // Try to find server ID from synced observation
          const obs = await this.offlineDb.getObservationByClientUuid(media.observationClientUuid);
          if (obs?.id) {
            observationId = obs.id;
          } else {
            throw new Error('Observation not yet synced - cannot upload media');
          }
        }

        // Reconstruct Blob from stored ArrayBuffer, then create FormData and upload.
        const blob = new Blob([media.data], { type: media.mimeType });
        const formData = new FormData();
        const file = new File([blob], media.fileName, { type: media.mimeType });
        formData.append('file', file);
        formData.append('clientUuid', media.clientUuid);

        const response = await firstValueFrom(
          this.http.post<any>(`${this.baseUrl}/observations/${observationId}/media`, formData)
        );

        // Move to cached media and remove from pending
        await this.offlineDb.cacheMedia({
          id: response.id,
          observationId: observationId,
          url: response.url,
          mimeType: media.mimeType
        });
        await this.offlineDb.removePendingMedia(media.clientUuid);
        
        console.log('Media uploaded successfully:', response.id);
        break;
      }
      case 'delete': {
        if (!item.serverId) {
          throw new Error('Cannot delete media without server ID');
        }
        await firstValueFrom(
          this.http.delete(`${this.baseUrl}/media/${item.serverId}`)
        );
        break;
      }
    }
  }

  // ========== Media Queue Methods ==========

  async queueMediaUpload(
    observationId: string,
    observationClientUuid: string,
    file: File
  ): Promise<string> {
    const clientUuid = crypto.randomUUID();

    // Attempt compression; fall back to original bytes on failure.
    let finalBlob: Blob = new Blob([await file.arrayBuffer()], { type: file.type });
    let finalFileName: string = file.name;
    let finalMimeType: string = file.type;

    try {
      const compressed = await compressImage(file, { maxWidth: 1600, maxHeight: 1600, quality: 0.8 });
      finalBlob = compressed.blob;
      finalFileName = compressed.fileName;
      finalMimeType = compressed.wasCompressed ? 'image/jpeg' : file.type;

      if (compressed.wasCompressed) {
        const pct = Math.round((1 - compressed.compressedSize / Math.max(1, compressed.originalSize)) * 100);
        console.log(`[media] Image compressed: ${formatBytes(compressed.originalSize)} → ${formatBytes(compressed.compressedSize)} (${pct}% reduction)`);
      }
    } catch (e) {
      console.warn('[media] Compression failed; using original bytes', e);
    }

    // Convert to ArrayBuffer before saving to IndexedDB.
    // Blobs cannot be stored in IndexedDB on Safari / private-browsing mode,
    // which throws "Error preparing Blob/File data to be stored in object store".
    const data = await finalBlob.arrayBuffer();

    await this.offlineDb.savePendingMedia({
      clientUuid,
      observationId,
      observationClientUuid,
      data,
      fileName: finalFileName,
      mimeType: finalMimeType,
      createdAt: new Date().toISOString(),
      status: 'pending',
      retryCount: 0
    });

    // Add to sync queue
    await this.offlineDb.addToSyncQueue({
      type: 'media',
      action: 'create',
      clientUuid,
      payload: {
        observationId,
        observationClientUuid,
        fileName: file.name,
        mimeType: file.type
      },
      status: 'pending',
      retryCount: 0,
      createdAt: new Date().toISOString()
    });

    await this.updatePendingCount();

    // Try to sync immediately if online
    if (navigator.onLine) {
      this.syncAll();
    }

    return clientUuid;
  }

  // ========== Manual Sync Trigger ==========

  async forceSync(): Promise<void> {
    if (!navigator.onLine) {
      this.showToast('Cannot sync while offline', 'error');
      return;
    }
    await this.syncAll();
  }
}
