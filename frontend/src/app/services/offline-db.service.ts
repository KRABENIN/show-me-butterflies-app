import { Injectable } from '@angular/core';
import Dexie, { Table } from 'dexie';

// ========== Species & Family Interfaces ==========

export interface CachedSpecies {
  id: string;
  commonName: string;
  scientificName: string;
  conservationStatus: string;
  speciesOfGreatestConcern: boolean;
  wingspanMinMm: number;
  wingspanMaxMm: number;
  flightPeriodStart: number;
  flightPeriodEnd: number;
  broodsPerYear: number;
  familyId: number;
  familyName: string;
  familyCommonName: string;
  createdAt: string;
  photoUrl?: string;
}

export interface CachedFamily {
  id: number;
  familyName: string;
  commonName: string;
  description: string;
}

// ========== Survey & Observation Interfaces ==========

export interface LocalSurvey {
  clientUuid: string;
  id: string;                    // Server ID (empty string if not synced)
  userId: string;
  startedAt: string;
  endedAt: string | null;
  lat: number | null;
  lng: number | null;
  locationName: string | null;
  title?: string | null;
  notes: string | null;
  createdAt: string;
  open: boolean;
  observationCount: number;
  synced: boolean;
  localOnly: boolean;
  // Legacy fields for migration compatibility
  serverId?: string;
  syncStatus?: 'pending' | 'synced' | 'conflict';
  lastModified?: string;
  projectId?: string;
  siteId?: string;
}

export interface LocalObservation {
  clientUuid: string;
  id: string;                    // Server ID (empty string if not synced)
  surveyId: string;              // Server survey ID
  surveyClientUuid: string;      // Client survey UUID
  speciesId: string;
  speciesCommonName: string;
  speciesScientificName: string;
  familyName: string;
  count: number;
  notes: string | null;
  observedAt: string;
  createdAt: string;
  synced: boolean;
  localOnly: boolean;
  // Legacy fields for migration compatibility
  serverId?: string;
  syncStatus?: 'pending' | 'synced' | 'conflict';
  lastModified?: string;
  lifeStage?: string;
  sex?: string;
  behavior?: string;
  confidence?: string;
}

// ========== Sync Queue Interface ==========

export interface SyncQueueItem {
  id?: number;
  type: 'survey' | 'observation' | 'media';
  action: 'create' | 'update' | 'delete' | 'close';
  clientUuid: string;
  serverId?: string;
  payload: any;
  status: 'pending' | 'syncing' | 'failed' | 'success';
  error?: string;
  retryCount: number;
  createdAt: string;
  lastAttempt?: string;
}

// ========== Media Interfaces ==========

export interface PendingMedia {
  clientUuid: string;
  observationId: string;
  observationClientUuid: string;
  /** Raw image bytes stored as ArrayBuffer (Blobs cannot be stored in IndexedDB on Safari / private mode). */
  data: ArrayBuffer;
  fileName: string;
  mimeType: string;
  createdAt: string;
  status: 'pending' | 'uploading' | 'failed';
  retryCount: number;
}

export interface CachedMedia {
  id: string;
  observationId: string;
  url: string;
  mimeType: string;
  /** Raw bytes if available offline (ArrayBuffer; Blobs cannot be stored in some IndexedDB environments). */
  data?: ArrayBuffer;
}

// ========== Dexie Database ==========

class MoButterflyDb extends Dexie {
  species!: Table<CachedSpecies, string>;
  families!: Table<CachedFamily, number>;
  surveys!: Table<LocalSurvey, string>;
  observations!: Table<LocalObservation, string>;
  syncQueue!: Table<SyncQueueItem, number>;
  pendingMedia!: Table<PendingMedia, string>;
  cachedMedia!: Table<CachedMedia, string>;
  metadata!: Table<{ key: string; value: any; updatedAt: string }, string>;

  constructor() {
    super('MoButterflyDb');

    // Version 3: Updated schema with all needed indexes
    this.version(3).stores({
      species: 'id, commonName, scientificName, familyName, familyId',
      families: 'id, familyName',
      surveys: 'clientUuid, id, userId, synced, startedAt, localOnly',
      observations: 'clientUuid, id, surveyClientUuid, surveyId, speciesId, synced, localOnly',
      syncQueue: '++id, type, action, clientUuid, status, createdAt',
      pendingMedia: 'clientUuid, observationId, observationClientUuid, status',
      cachedMedia: 'id, observationId',
      metadata: 'key'
    }).upgrade(tx => {
      // Migration: update existing records to new schema if needed
      return tx.table('surveys').toCollection().modify(survey => {
        // Ensure new fields exist
        if (survey.id === undefined) survey.id = survey.serverId || '';
        if (survey.synced === undefined) survey.synced = survey.syncStatus === 'synced';
        if (survey.localOnly === undefined) survey.localOnly = !survey.serverId;
        if (survey.open === undefined) survey.open = !survey.endedAt;
        if (survey.observationCount === undefined) survey.observationCount = 0;
        if (survey.createdAt === undefined) survey.createdAt = survey.startedAt;
        if (survey.endedAt === undefined) survey.endedAt = null;
        if (survey.lat === undefined) survey.lat = null;
        if (survey.lng === undefined) survey.lng = null;
        if (survey.locationName === undefined) survey.locationName = null;
        if (survey.notes === undefined) survey.notes = null;
      });
    });

    // Keep old versions for backward compatibility
    this.version(2).stores({
      species: 'id, commonName, scientificName, familyName',
      surveys: 'clientUuid, serverId, userId, syncStatus, startedAt',
      observations: 'clientUuid, serverId, surveyClientUuid, speciesId, syncStatus',
      syncQueue: '++id, type, action, clientUuid, createdAt',
      pendingMedia: 'clientUuid, observationId, observationClientUuid, status',
      cachedMedia: 'id, observationId'
    });

    this.version(1).stores({
      species: 'id, commonName, scientificName, familyName',
      surveys: 'clientUuid, serverId, userId, syncStatus, startedAt',
      observations: 'clientUuid, serverId, surveyClientUuid, speciesId, syncStatus',
      syncQueue: '++id, type, action, clientUuid, createdAt'
    });
  }
}

@Injectable({
  providedIn: 'root'
})
export class OfflineDbService {
  private db: MoButterflyDb;

  constructor() {
    this.db = new MoButterflyDb();
  }

  // ========== Species ==========

  async cacheSpecies(species: CachedSpecies[]): Promise<void> {
    await this.db.species.bulkPut(species);
    await this.setMetadata('speciesCachedAt', new Date().toISOString());
  }

  async getCachedSpecies(params?: { familyId?: number; q?: string }): Promise<CachedSpecies[]> {
    let collection = this.db.species.toCollection();

    if (params?.familyId) {
      collection = this.db.species.where('familyId').equals(params.familyId);
    }

    let results = await collection.toArray();

    if (params?.q) {
      const lowerQuery = params.q.toLowerCase();
      results = results.filter(s =>
        s.commonName.toLowerCase().includes(lowerQuery) ||
        s.scientificName.toLowerCase().includes(lowerQuery)
      );
    }

    return results;
  }

  async getSpeciesById(id: string): Promise<CachedSpecies | undefined> {
    return this.db.species.get(id);
  }

  async searchSpecies(query: string): Promise<CachedSpecies[]> {
    const lowerQuery = query.toLowerCase();
    return this.db.species
      .filter(s =>
        s.commonName.toLowerCase().includes(lowerQuery) ||
        s.scientificName.toLowerCase().includes(lowerQuery)
      )
      .toArray();
  }

  async isSpeciesCached(): Promise<boolean> {
    const cachedAt = await this.getMetadata('speciesCachedAt');
    return !!cachedAt;
  }

  // ========== Families ==========

  async cacheFamilies(families: CachedFamily[]): Promise<void> {
    await this.db.families.bulkPut(families);
    await this.setMetadata('familiesCachedAt', new Date().toISOString());
  }

  async getCachedFamilies(): Promise<CachedFamily[]> {
    return this.db.families.toArray();
  }

  async getFamilyById(id: number): Promise<CachedFamily | undefined> {
    return this.db.families.get(id);
  }

  // ========== Surveys ==========

  async saveSurvey(survey: LocalSurvey): Promise<void> {
    await this.db.surveys.put(survey);
  }

  async getSurveys(): Promise<LocalSurvey[]> {
    return this.db.surveys.orderBy('startedAt').reverse().toArray();
  }

  async getSurvey(clientUuid: string): Promise<LocalSurvey | undefined> {
    return this.db.surveys.get(clientUuid);
  }

  /** Alias for getSurvey - used by ApiService */
  async getSurveyByClientUuid(clientUuid: string): Promise<LocalSurvey | undefined> {
    return this.getSurvey(clientUuid);
  }

  async getPendingSurveys(): Promise<LocalSurvey[]> {
    return this.db.surveys.where('synced').equals(0).toArray();
  }

  async updateSurveyServerId(clientUuid: string, serverId: string): Promise<void> {
    await this.db.surveys.update(clientUuid, {
      id: serverId,
      serverId: serverId,  // Keep for legacy
      synced: true,
      localOnly: false,
      syncStatus: 'synced'  // Keep for legacy
    });
  }

  async deleteSurvey(clientUuid: string): Promise<void> {
    await this.db.surveys.delete(clientUuid);
    await this.db.observations.where('surveyClientUuid').equals(clientUuid).delete();
  }

  // ========== Observations ==========

  async saveObservation(observation: LocalObservation): Promise<void> {
    await this.db.observations.put(observation);
  }

  async getObservationsForSurvey(surveyClientUuid: string): Promise<LocalObservation[]> {
    return this.db.observations.where('surveyClientUuid').equals(surveyClientUuid).toArray();
  }

  /** Alias for getObservationsForSurvey - used by ApiService */
  async getObservationsBySurvey(surveyClientUuid: string): Promise<LocalObservation[]> {
    return this.getObservationsForSurvey(surveyClientUuid);
  }

  async getObservation(clientUuid: string): Promise<LocalObservation | undefined> {
    return this.db.observations.get(clientUuid);
  }

  async getObservationByClientUuid(clientUuid: string): Promise<LocalObservation | undefined> {
    return this.db.observations.get(clientUuid);
  }

  async getAllObservations(): Promise<LocalObservation[]> {
    return this.db.observations.toArray();
  }

  async getPendingObservations(): Promise<LocalObservation[]> {
    return this.db.observations.where('synced').equals(0).toArray();
  }

  async updateObservationServerId(clientUuid: string, serverId: string): Promise<void> {
    await this.db.observations.update(clientUuid, {
      id: serverId,
      serverId: serverId,  // Keep for legacy
      synced: true,
      localOnly: false,
      syncStatus: 'synced'  // Keep for legacy
    });
  }

  async deleteObservation(clientUuid: string): Promise<void> {
    await this.db.observations.delete(clientUuid);
  }

  // ========== Sync Queue ==========

  async addToSyncQueue(item: Omit<SyncQueueItem, 'id'>): Promise<void> {
    await this.db.syncQueue.add(item as SyncQueueItem);
  }

  async getSyncQueue(): Promise<SyncQueueItem[]> {
    return this.db.syncQueue.orderBy('createdAt').toArray();
  }

  async getPendingQueueItems(): Promise<SyncQueueItem[]> {
    return this.db.syncQueue.where('status').equals('pending').toArray();
  }

  async getFailedQueueItems(): Promise<SyncQueueItem[]> {
    return this.db.syncQueue.where('status').equals('failed').toArray();
  }

  async getPendingCount(): Promise<number> {
    const pending = await this.db.syncQueue.where('status').equals('pending').count();
    const failed = await this.db.syncQueue.where('status').equals('failed').count();
    return pending + failed;
  }

  async updateQueueItem(item: SyncQueueItem): Promise<void> {
    if (item.id !== undefined) {
      await this.db.syncQueue.put(item);
    }
  }

  async removeFromQueue(id: number): Promise<void> {
    await this.db.syncQueue.delete(id);
  }

  async removeSyncQueueItem(id: number): Promise<void> {
    await this.db.syncQueue.delete(id);
  }

  async clearSyncQueue(): Promise<void> {
    await this.db.syncQueue.clear();
  }

  // ========== Media ==========

  async savePendingMedia(media: PendingMedia): Promise<void> {
    await this.db.pendingMedia.put(media);
  }

  async getPendingMedia(): Promise<PendingMedia[]> {
    return this.db.pendingMedia.toArray();
  }

  async getPendingMediaForObservation(observationClientUuid: string): Promise<PendingMedia[]> {
    return this.db.pendingMedia
      .where('observationClientUuid')
      .equals(observationClientUuid)
      .toArray();
  }

  async removePendingMedia(clientUuid: string): Promise<void> {
    await this.db.pendingMedia.delete(clientUuid);
  }


  // When user deletes a pending (offline) photo, we must remove BOTH:
  // 1) the blob row in pendingMedia, and
  // 2) the corresponding syncQueue item (otherwise it keeps trying to upload later)
  async removePendingMediaAndQueueItem(clientUuid: string): Promise<void> {
    await this.db.pendingMedia.delete(clientUuid);
    await this.db.syncQueue.where('clientUuid').equals(clientUuid).delete();
  }

  async cacheMedia(media: CachedMedia): Promise<void> {
    await this.db.cachedMedia.put(media);
  }

  async getCachedMediaForObservation(observationId: string): Promise<CachedMedia[]> {
    return this.db.cachedMedia.where('observationId').equals(observationId).toArray();
  }

  async getCachedMedia(mediaId: string): Promise<CachedMedia | undefined> {
    return this.db.cachedMedia.get(mediaId);
  }


  async removeCachedMedia(mediaId: string): Promise<void> {
    await this.db.cachedMedia.delete(mediaId);
  }

  // ========== Metadata ==========

  async setMetadata(key: string, value: any): Promise<void> {
    await this.db.metadata.put({ key, value, updatedAt: new Date().toISOString() });
  }

  async getMetadata(key: string): Promise<any> {
    const item = await this.db.metadata.get(key);
    return item?.value;
  }

  // ========== Utility ==========

  async clearAll(): Promise<void> {
    await this.db.species.clear();
    await this.db.families.clear();
    await this.db.surveys.clear();
    await this.db.observations.clear();
    await this.db.syncQueue.clear();
    await this.db.pendingMedia.clear();
    await this.db.cachedMedia.clear();
    await this.db.metadata.clear();
  }

  async getStats(): Promise<{
    speciesCount: number;
    familyCount: number;
    surveyCount: number;
    observationCount: number;
    pendingSyncCount: number;
    pendingMediaCount: number;
  }> {
    const [speciesCount, familyCount, surveyCount, observationCount, pendingSyncCount, pendingMediaCount] = await Promise.all([
      this.db.species.count(),
      this.db.families.count(),
      this.db.surveys.count(),
      this.db.observations.count(),
      this.getPendingCount(),
      this.db.pendingMedia.count()
    ]);

    return {
      speciesCount,
      familyCount,
      surveyCount,
      observationCount,
      pendingSyncCount,
      pendingMediaCount
    };
  }
}
