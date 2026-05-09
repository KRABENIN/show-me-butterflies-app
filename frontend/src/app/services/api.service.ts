import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, throwError, of } from 'rxjs';
import { catchError, retry, tap } from 'rxjs/operators';
import { environment } from '../../environments/environment';

// ========== Species Interfaces ==========

export interface ButterflyFamily {
  id: number;
  familyName: string;
  commonName: string;
  description: string;
}

export interface Species {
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
  // Phase 2: Field identification content
  fieldIdentificationNotes?: string;
  habitatNotes?: string;
  // Phase 2: Placeholder and morph support
  placeholder?: boolean;
  morph?: boolean;
  parentSpeciesId?: string;
  parentSpeciesName?: string;
  morphType?: 'COLOR' | 'SEASONAL' | 'SUBSPECIES';
  morphCount?: number;
}

export interface SpeciesPage {
  content: Species[];
  pageable: { pageNumber: number; pageSize: number };
  last: boolean;
  totalPages: number;
  totalElements: number;
  first: boolean;
  size: number;
  number: number;
  numberOfElements: number;
  empty: boolean;
}

export interface SpeciesSearchParams {
  page?: number;
  size?: number;
  familyId?: number;
  family?: string;
  q?: string;
  // Phase 2: Additional filter params
  includePlaceholders?: boolean;
  includeMorphs?: boolean;
}

export interface SpeciesPhoto {
  url: string;
  attribution?: string;
  license?: string;
  source?: string;
}

// Phase 2: Field Guide search params
export interface FieldGuideSearchParams {
  page?: number;
  size?: number;
  familyId?: number;
  q?: string;
}

// ========== Survey Interfaces ==========

// Phase 3.1.1: Participant info
export interface Participant {
  userId: string;
  userEmail: string;
  addedAt?: string;
}

// Phase 3.1.1: Wind direction options
export type WindDirection = 'N' | 'NE' | 'E' | 'SE' | 'S' | 'SW' | 'W' | 'NW';

// Phase 3.1.1: Weather status options
export const WEATHER_STATUS_OPTIONS = [
  'Clear', 'Partly Cloudy', 'Overcast', 'Rain', 'Storm', 'Snow', 'Fog', 'Windy'
] as const;
export type WeatherStatus = typeof WEATHER_STATUS_OPTIONS[number];

// Phase 3.1.1: Wind direction dropdown options
export const WIND_DIRECTION_OPTIONS: WindDirection[] = ['N', 'NE', 'E', 'SE', 'S', 'SW', 'W', 'NW'];

export interface Survey {
  id: string;
  clientUuid: string;
  userId: string;
  startedAt: string;
  endedAt: string | null;
  lat: number | null;
  lng: number | null;
  locationName: string | null;
  title?: string | null;
  notes: string | null;
  observationCount?: number;
  createdAt: string;
  updatedAt?: string;
  open?: boolean;
  // Extended fields
  siteId?: string;
  siteName?: string;
  projectId?: string;
  projectName?: string;
  groupId?: string;
  groupName?: string;
  // Protocol fields
  observersCount?: number;
  durationMinutes?: number;
  distanceMeters?: number;
  areaSqMeters?: number;
  // Weather fields
  tempF?: number;
  windMph?: number;
  cloudCoverPct?: number;
  habitatType?: string;
  // Phase 3.1.1: Weather conditions
  weatherStatus?: string;
  windDirection?: WindDirection;
  // Phase 3.1.1: Participants
  participantsFreeText?: string;
  participants?: Participant[];
  // Computed flags
  researchSurvey?: boolean;
  groupSurvey?: boolean;
  // Offline-only flag: true when survey exists only in local IndexedDB, not yet synced
  localOnly?: boolean;
}

export interface SurveyPage {
  content: Survey[];
  pageable: { pageNumber: number; pageSize: number };
  totalPages: number;
  totalElements: number;
  first: boolean;
  last: boolean;
  empty: boolean;
  number: number;
  size: number;
}

export interface CreateSurveyRequest {
  clientUuid: string;
  startedAt: string;
  endedAt?: string;
  lat?: number;
  lng?: number;
  locationName?: string;
  title?: string;
  notes?: string;
  // Site/Project
  siteId?: string;
  projectId?: string;
  // Protocol fields
  observersCount?: number;
  durationMinutes?: number;
  distanceMeters?: number;
  areaSqMeters?: number;
  // Weather fields
  tempF?: number;
  windMph?: number;
  cloudCoverPct?: number;
  habitatType?: string;
  // Phase 3.1.1: Weather conditions
  weatherStatus?: string;
  windDirection?: WindDirection;
  // Phase 3.1.1: Participants
  participantsFreeText?: string;
  participantUserIds?: string[];
}

export interface UpdateSurveyRequest {
  startedAt?: string;
  endedAt?: string;
  lat?: number;
  lng?: number;
  locationName?: string;
  title?: string;
  notes?: string;
  // Site
  siteId?: string;
  // Protocol fields
  observersCount?: number;
  durationMinutes?: number;
  distanceMeters?: number;
  areaSqMeters?: number;
  // Weather fields
  tempF?: number;
  windMph?: number;
  cloudCoverPct?: number;
  habitatType?: string;
  // Phase 3.1.1: Weather conditions
  weatherStatus?: string;
  windDirection?: WindDirection;
  // Phase 3.1.1: Participants
  participantsFreeText?: string;
  participantUserIds?: string[];
}

// ========== Observation Interfaces ==========

export interface Observation {
  id: string;
  clientUuid: string;
  surveyId: string;
  speciesId: string;
  speciesCommonName: string;
  speciesScientificName: string;
  count: number;
  notes: string | null;
  observedAt: string;
  createdAt: string;
  // Offline-only flag: present when observation has not yet synced to the server
  localOnly?: boolean;
  // Enrichment fields
  lifeStage?: string | null;
  sex?: string;
  behavior?: string | null;
  hostPlant?: string;
  microhabitat?: string;
  confidence?: string | null;
  // Verification fields
  verificationStatus?: string | null;
  verifiedByUserId?: string;
  verifiedAt?: string;
  verificationNotes?: string | null;
  unresolvedFlagCount?: number;
  // Extended fields (Phase 1)
  familyId?: number;
  familyName?: string;
  familyCommonName?: string;
  surveyStartedAt?: string | null;
  surveyLocationName?: string | null;
  siteId?: string;
  siteName?: string | null;
  projectId?: string;
  projectName?: string;
  hasMedia?: boolean | null;
  mediaCount?: number | null;

}

export interface ObservationPage {
  content: Observation[];
  pageable: { pageNumber: number; pageSize: number };
  totalPages: number;
  totalElements: number;
  first: boolean;
  last: boolean;
  empty: boolean;
  number: number;
  size: number;
}

export interface ObservationSearchParams {
  page?: number;
  size?: number;
  speciesId?: string;
  familyId?: number;
  surveyId?: string;
  siteId?: string;
  startDate?: string;  // YYYY-MM-DD
  endDate?: string;    // YYYY-MM-DD
  q?: string;
}

export interface ObservationStats {
  totalObservations: number;
  uniqueSpecies: number;
}

export interface CreateObservationRequest {
  clientUuid: string;
  speciesId: string;
  count: number;
  notes?: string;
  observedAt: string;
  // Enrichment fields
  lifeStage?: string;
  sex?: string;
  behavior?: string;
  hostPlant?: string;
  microhabitat?: string;
  confidence?: string;
}

export interface UpdateObservationRequest {
  speciesId?: string;
  count?: number;
  notes?: string;
  observedAt?: string;
  lifeStage?: string;
  sex?: string;
  behavior?: string;
  hostPlant?: string;
  microhabitat?: string;
  confidence?: string;
}

// ========== Export Interfaces ==========

export interface ExportObservationsOptions {
  surveyId?: string;
  projectId?: string;
  includeMedia?: boolean;
  format: 'csv' | 'json' | 'docx' | 'pdf';
}

// ========== Groups / Membership / Sites / Projects Interfaces ==========

export type GroupRole = 'ADMIN' | 'REVIEWER' | 'MEMBER' | string;

export interface GroupDto {
  id: string;
  name: string;
  description?: string | null;
  createdAt?: string | null;
  createdByUserId?: string | null;
  memberCount?: number | null;
  projectCount?: number | null;
  siteCount?: number | null;
  currentUserRole?: GroupRole | null;
}

export interface CreateGroupRequest {
  name: string;
  description?: string | null;
}

export interface GroupMembershipDto {
  id: string;
  groupId: string;
  groupName?: string | null;
  userId: string;
  userEmail: string;
  role: GroupRole;
  joinedAt?: string | null;
  invitedByUserId?: string | null;
}

export interface AddMemberRequest {
  email: string;
  role?: GroupRole | null;
}

export interface UpdateMemberRoleRequest {
  role: GroupRole;
}


// These are safe to include even if you disable Sites/Projects UI for now.
export interface SiteDto {
  id: string;
  groupId: string;
  groupName?: string | null;
  name: string;
  description?: string | null;
  lat?: number | null;
  lng?: number | null;
  county?: string | null;
  habitatType?: string | null;
  accessNotes?: string | null;
  isActive?: boolean | null;
  createdAt?: string | null;
  createdByUserId?: string | null;
  surveyCount?: number | null;
}

export interface CreateSiteRequest {
  name: string;
  description?: string | null;
  lat?: number | null;
  lng?: number | null;
  county?: string | null;
  habitatType?: string | null;
  accessNotes?: string | null;
  isActive?: boolean | null;
}

export interface UpdateSiteRequest {
  name?: string | null;
  description?: string | null;
  lat?: number | null;
  lng?: number | null;
  county?: string | null;
  habitatType?: string | null;
  accessNotes?: string | null;
  isActive?: boolean | null;
}

export interface ProjectDto {
  id: string;
  groupId: string;
  groupName?: string | null;
  name: string;
  description?: string | null;
  protocolNotes?: string | null;
  startDate?: string | null; // YYYY-MM-DD
  endDate?: string | null;   // YYYY-MM-DD
  isActive?: boolean | null;
  createdAt?: string | null;
  createdByUserId?: string | null;
  surveyCount?: number | null;
  observationCount?: number | null;
}

export interface CreateProjectRequest {
  name: string;
  description?: string | null;
  protocolNotes?: string | null;
  startDate?: string | null;
  endDate?: string | null;
  isActive?: boolean | null;
}

export interface UpdateProjectRequest {
  name?: string | null;
  description?: string | null;
  protocolNotes?: string | null;
  startDate?: string | null;
  endDate?: string | null;
  isActive?: boolean | null;
}


export interface VerifyObservationRequest {
  status: 'VERIFIED' | 'REJECTED' | 'NEEDS_INFO';
  notes?: string | null;
}


@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private readonly baseUrl = environment.apiBaseUrl;
  private photosCache = new Map<string, { photos: SpeciesPhoto[]; timestamp: number }>();
  private readonly CACHE_TTL = 24 * 60 * 60 * 1000; // 24 hours

  constructor(private http: HttpClient) {}

  // ========== Species Endpoints ==========

  getFamilies(): Observable<ButterflyFamily[]> {
    return this.http.get<ButterflyFamily[]>(this.baseUrl + '/families').pipe(
      retry(2),
      catchError(this.handleError)
    );
  }

  getSpecies(params: SpeciesSearchParams = {}): Observable<SpeciesPage> {
    let httpParams = new HttpParams();
    if (params.page !== undefined) {
      httpParams = httpParams.set('page', params.page.toString());
    }
    if (params.size !== undefined) {
      httpParams = httpParams.set('size', params.size.toString());
    }
    if (params.familyId !== undefined) {
      httpParams = httpParams.set('familyId', params.familyId.toString());
    }
    if (params.family) {
      httpParams = httpParams.set('family', params.family);
    }
    if (params.q) {
      httpParams = httpParams.set('q', params.q);
    }
    if (params.includePlaceholders !== undefined) {
      httpParams = httpParams.set('includePlaceholders', params.includePlaceholders.toString());
    }
    if (params.includeMorphs !== undefined) {
      httpParams = httpParams.set('includeMorphs', params.includeMorphs.toString());
    }

    return this.http.get<SpeciesPage>(this.baseUrl + '/species', { params: httpParams }).pipe(
      retry(2),
      catchError(this.handleError)
    );
  }

  /**
   * Get species by ID.
   */
  getSpeciesById(id: string): Observable<Species> {
    return this.http.get<Species>(this.baseUrl + '/species/' + id).pipe(
      retry(2),
      catchError(this.handleError)
    );
  }

  /**
   * Get photos for a species from iNaturalist.
   * Uses in-memory cache with 24-hour TTL.
   */
  getSpeciesPhotos(speciesId: string): Observable<SpeciesPhoto[]> {
    // Check cache first
    const cached = this.photosCache.get(speciesId);
    if (cached && (Date.now() - cached.timestamp) < this.CACHE_TTL) {
      return of(cached.photos);
    }

    return this.http.get<SpeciesPhoto[]>(this.baseUrl + '/species/' + speciesId + '/photos').pipe(
      retry(2),
      tap(photos => {
        // Cache the result
        this.photosCache.set(speciesId, { photos, timestamp: Date.now() });
      }),
      catchError(this.handleError)
    );
  }

  /**
   * Get morphs for a species (Phase 2).
   */
  getSpeciesMorphs(speciesId: string): Observable<Species[]> {
    return this.http.get<Species[]>(this.baseUrl + '/species/' + speciesId + '/morphs').pipe(
      retry(2),
      catchError(this.handleError)
    );
  }

  /**
   * Back-compat alias used by SpeciesListComponent.
   * Delegates to getSpeciesMorphs.
   */
  getMorphsForSpecies(speciesId: string): Observable<Species[]> {
    return this.getSpeciesMorphs(speciesId);
  }

  /**
   * Back-compat alias used by SpeciesListComponent.
   * Field Guide should exclude placeholders + morphs by default.
   */
  getFieldGuideSpecies(params: SpeciesSearchParams = {}): Observable<SpeciesPage> {
    return this.getSpecies({
      ...params,
      includePlaceholders: false,
      includeMorphs: false
    });
  }

  // ========== Phase 2: Placeholder and Morph Reference Endpoints ==========

  /**
   * Get all placeholder species (admin/documentation)
   */
  getPlaceholderSpecies(): Observable<Species[]> {
    return this.http.get<Species[]>(this.baseUrl + '/species/placeholders').pipe(
      retry(2),
      catchError(this.handleError)
    );
  }

  /**
   * Get all morph species, optionally filtered by type
   */
  getMorphSpecies(morphType?: 'COLOR' | 'SEASONAL' | 'SUBSPECIES'): Observable<Species[]> {
    let httpParams = new HttpParams();
    if (morphType) {
      httpParams = httpParams.set('type', morphType);
    }

    return this.http.get<Species[]>(this.baseUrl + '/species/morphs', { params: httpParams }).pipe(
      retry(2),
      catchError(this.handleError)
    );
  }

  // ========== Survey Endpoints ==========

  getSurveys(page: number = 0, size: number = 20): Observable<SurveyPage> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    return this.http.get<SurveyPage>(this.baseUrl + '/surveys', { params }).pipe(
      retry(2),
      catchError(this.handleError)
    );
  }

  getSurvey(id: string): Observable<Survey> {
    return this.http.get<Survey>(this.baseUrl + '/surveys/' + id).pipe(
      retry(2),
      catchError(this.handleError)
    );
  }

  createSurvey(request: CreateSurveyRequest): Observable<Survey> {
    return this.http.post<Survey>(this.baseUrl + '/surveys', request).pipe(
      catchError(this.handleError)
    );
  }

  updateSurvey(id: string, request: UpdateSurveyRequest): Observable<Survey> {
    return this.http.put<Survey>(this.baseUrl + '/surveys/' + id, request).pipe(
      catchError(this.handleError)
    );
  }

  closeSurvey(id: string): Observable<Survey> {
    return this.http.post<Survey>(this.baseUrl + '/surveys/' + id + '/close', {}).pipe(
      catchError(this.handleError)
    );
  }

  deleteSurvey(id: string): Observable<void> {
    return this.http.delete<void>(this.baseUrl + '/surveys/' + id).pipe(
      catchError(this.handleError)
    );
  }

  // ========== Observation Endpoints ==========

  /**
   * Get observations for a specific survey.
   */
  getObservations(surveyId: string): Observable<Observation[]> {
    return this.http.get<Observation[]>(this.baseUrl + '/surveys/' + surveyId + '/observations').pipe(
      retry(2),
      catchError(this.handleError)
    );
  }

  /**
   * Get all observations for the authenticated user with optional filters.
   * Phase 1: New endpoint
   */
  getMyObservations(params: ObservationSearchParams = {}): Observable<ObservationPage> {
    let httpParams = new HttpParams();
    
    if (params.page !== undefined) {
      httpParams = httpParams.set('page', params.page.toString());
    }
    if (params.size !== undefined) {
      httpParams = httpParams.set('size', params.size.toString());
    }
    if (params.speciesId) {
      httpParams = httpParams.set('speciesId', params.speciesId);
    }
    if (params.familyId !== undefined) {
      httpParams = httpParams.set('familyId', params.familyId.toString());
    }
    if (params.surveyId) {
      httpParams = httpParams.set('surveyId', params.surveyId);
    }
    if (params.siteId) {
      httpParams = httpParams.set('siteId', params.siteId);
    }
    if (params.startDate) {
      httpParams = httpParams.set('startDate', params.startDate);
    }
    if (params.endDate) {
      httpParams = httpParams.set('endDate', params.endDate);
    }
    if (params.q) {
      httpParams = httpParams.set('q', params.q);
    }

    return this.http.get<ObservationPage>(this.baseUrl + '/observations/my', { params: httpParams }).pipe(
      retry(2),
      catchError(this.handleError)
    );
  }

  /**
   * Get observation statistics for the authenticated user.
   * Phase 1: New endpoint
   */
  getMyObservationStats(): Observable<ObservationStats> {
    return this.http.get<ObservationStats>(this.baseUrl + '/observations/my/stats').pipe(
      retry(2),
      catchError(this.handleError)
    );
  }

  /**
   * Get life list (species IDs the user has observed).
   * Phase 1: New endpoint
   */
  getLifeList(): Observable<string[]> {
    return this.http.get<string[]>(this.baseUrl + '/observations/my/life-list').pipe(
      retry(2),
      catchError(this.handleError)
    );
  }

  /**
   * Get a single observation by ID.
   */
  getObservation(id: string): Observable<Observation> {
    return this.http.get<Observation>(this.baseUrl + '/observations/' + id).pipe(
      retry(2),
      catchError(this.handleError)
    );
  }

  createObservation(surveyId: string, request: CreateObservationRequest): Observable<Observation> {
    return this.http.post<Observation>(this.baseUrl + '/surveys/' + surveyId + '/observations', request).pipe(
      catchError(this.handleError)
    );
  }

  updateObservation(id: string, request: UpdateObservationRequest): Observable<Observation> {
    return this.http.put<Observation>(this.baseUrl + '/observations/' + id, request).pipe(
      catchError(this.handleError)
    );
  }

  deleteObservation(id: string): Observable<void> {
    return this.http.delete<void>(this.baseUrl + '/observations/' + id).pipe(
      catchError(this.handleError)
    );
  }


  // ========== Groups Endpoints (Phase 3) ==========

  getMyGroups(): Observable<GroupDto[]> {
    return this.http.get<GroupDto[]>(this.baseUrl + '/groups').pipe(
      catchError(this.handleError)
    );
  }

  createGroup(request: CreateGroupRequest): Observable<GroupDto> {
    return this.http.post<GroupDto>(this.baseUrl + '/groups', request).pipe(
      catchError(this.handleError)
    );
  }

  getGroup(groupId: string): Observable<GroupDto> {
    return this.http.get<GroupDto>(this.baseUrl + '/groups/' + groupId).pipe(
      catchError(this.handleError)
    );
  }

  getGroupMembers(groupId: string): Observable<GroupMembershipDto[]> {
    return this.http.get<GroupMembershipDto[]>(this.baseUrl + '/groups/' + groupId + '/members').pipe(
      catchError(this.handleError)
    );
  }

  addGroupMember(groupId: string, request: AddMemberRequest): Observable<GroupMembershipDto> {
    return this.http.post<GroupMembershipDto>(this.baseUrl + '/groups/' + groupId + '/members', request).pipe(
      catchError(this.handleError)
    );
  }

  updateMemberRole(groupId: string, userId: string, request: UpdateMemberRoleRequest): Observable<GroupMembershipDto> {
    return this.http.put<GroupMembershipDto>(this.baseUrl + '/groups/' + groupId + '/members/' + userId, request).pipe(
      catchError(this.handleError)
    );
  }

  removeMember(groupId: string, userId: string): Observable<void> {
    return this.http.delete<void>(this.baseUrl + '/groups/' + groupId + '/members/' + userId).pipe(
      catchError(this.handleError)
    );
  }

  joinGroup(groupId: string): Observable<GroupMembershipDto> {
    return this.http.post<GroupMembershipDto>(this.baseUrl + '/groups/' + groupId + '/join', {}).pipe(
      catchError(this.handleError)
    );
  }

  leaveGroup(groupId: string): Observable<void> {
    return this.http.post<void>(this.baseUrl + '/groups/' + groupId + '/leave', {}).pipe(
      catchError(this.handleError)
    );
  }

  // ========== Sites Endpoints (Phase 3) ==========

  getGroupSites(groupId: string, activeOnly: boolean = false): Observable<SiteDto[]> {
    let params = new HttpParams();
    if (activeOnly) {
      params = params.set('activeOnly', 'true');
    }
    return this.http.get<SiteDto[]>(this.baseUrl + '/groups/' + groupId + '/sites', { params }).pipe(
      catchError(this.handleError)
    );
  }

  createSite(groupId: string, request: CreateSiteRequest): Observable<SiteDto> {
    return this.http.post<SiteDto>(this.baseUrl + '/groups/' + groupId + '/sites', request).pipe(
      catchError(this.handleError)
    );
  }

  getMySites(): Observable<SiteDto[]> {
    return this.http.get<SiteDto[]>(this.baseUrl + '/sites').pipe(
      catchError(this.handleError)
    );
  }

  getSite(siteId: string): Observable<SiteDto> {
    return this.http.get<SiteDto>(this.baseUrl + '/sites/' + siteId).pipe(
      catchError(this.handleError)
    );
  }

  updateSite(siteId: string, request: UpdateSiteRequest): Observable<SiteDto> {
    return this.http.put<SiteDto>(this.baseUrl + '/sites/' + siteId, request).pipe(
      catchError(this.handleError)
    );
  }

  deleteSite(siteId: string): Observable<void> {
    return this.http.delete<void>(this.baseUrl + '/sites/' + siteId).pipe(
      catchError(this.handleError)
    );
  }

  // ========== Projects Endpoints (Phase 3) ==========

  getGroupProjects(groupId: string, activeOnly: boolean = false): Observable<ProjectDto[]> {
    let params = new HttpParams();
    if (activeOnly) {
      params = params.set('activeOnly', 'true');
    }
    return this.http.get<ProjectDto[]>(this.baseUrl + '/groups/' + groupId + '/projects', { params }).pipe(
      catchError(this.handleError)
    );
  }

  createProject(groupId: string, request: CreateProjectRequest): Observable<ProjectDto> {
    return this.http.post<ProjectDto>(this.baseUrl + '/groups/' + groupId + '/projects', request).pipe(
      catchError(this.handleError)
    );
  }

  getMyProjects(): Observable<ProjectDto[]> {
    return this.http.get<ProjectDto[]>(this.baseUrl + '/projects').pipe(
      catchError(this.handleError)
    );
  }

  getMostRecentProject(): Observable<ProjectDto | null> {
    return this.http.get<ProjectDto>(this.baseUrl + '/projects/recent').pipe(
      catchError((error) => {
        if (error.status === 204) {
          return of(null);
        }
        return this.handleError(error);
      })
    );
  }

  getProject(projectId: string): Observable<ProjectDto> {
    return this.http.get<ProjectDto>(this.baseUrl + '/projects/' + projectId).pipe(
      catchError(this.handleError)
    );
  }

  updateProject(projectId: string, request: UpdateProjectRequest): Observable<ProjectDto> {
    return this.http.put<ProjectDto>(this.baseUrl + '/projects/' + projectId, request).pipe(
      catchError(this.handleError)
    );
  }

  deleteProject(projectId: string): Observable<void> {
    return this.http.delete<void>(this.baseUrl + '/projects/' + projectId).pipe(
      catchError(this.handleError)
    );
  }
  
  // ========== Export Endpoints (Phase 1.1) ==========

  /**
   * Export a single survey's observations.
   * GET /api/export/surveys/{surveyId}?format=csv|json
   */



  exportSurvey(surveyId: string, format: 'csv' | 'json' | 'docx' | 'pdf'): Observable<Blob> {
    const params = new HttpParams().set('format', format);
    return this.http.get(this.baseUrl + '/export/surveys/' + surveyId, {
      params,
      responseType: 'blob'
    }).pipe(
      catchError(this.handleError)
    );
  }

  /**
   * Export all of the user's surveys.
   * GET /api/export/my-surveys?format=csv|json
   */
  exportMySurveys(format: 'csv' | 'json' | 'docx' | 'pdf'): Observable<Blob> {
    const params = new HttpParams().set('format', format);
    return this.http.get(this.baseUrl + '/export/my-surveys', {
      params,
      responseType: 'blob'
    }).pipe(
      catchError(this.handleError)
    );
  }

  /**
   * Export a project's surveys.
   * GET /api/export/projects/{projectId}?format=csv|json
   */
  exportProject(projectId: string, format: 'csv' | 'json' | 'docx' | 'pdf'): Observable<Blob> {
    const params = new HttpParams().set('format', format);
    return this.http.get(this.baseUrl + '/export/projects/' + projectId, {
      params,
      responseType: 'blob'
    }).pipe(
      catchError(this.handleError)
    );
  }

  /**
   * Export observations with optional filters.
   * GET /api/export/observations?surveyId=X&projectId=Y&includeMedia=true|false&format=csv|json
   */
  exportObservations(options: ExportObservationsOptions): Observable<Blob> {
    let params = new HttpParams().set('format', options.format);
    
    if (options.surveyId) {
      params = params.set('surveyId', options.surveyId);
    }
    if (options.projectId) {
      params = params.set('projectId', options.projectId);
    }
    if (options.includeMedia !== undefined) {
      params = params.set('includeMedia', options.includeMedia.toString());
    }

    return this.http.get(this.baseUrl + '/export/observations', {
      params,
      responseType: 'blob'
    }).pipe(
      catchError(this.handleError)
    );
  }

  // ========== Download Helper ==========

  /**
   * Trigger a file download from a Blob.
   * Creates a temporary link, clicks it, then cleans up.
   */
  downloadBlob(blob: Blob, filename: string): void {
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    link.style.display = 'none';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.URL.revokeObjectURL(url);
  }

  // ========== Error Handler ==========

  private handleError(error: any): Observable<never> {
    console.error('API Error:', error);

    let message = 'An unexpected error occurred';

    if (error.status === 0) {
      message = 'Unable to connect to server. Please check your internet connection.';
    } else if (error.status === 401) {
      message = 'Please log in to continue.';
    } else if (error.status === 403) {
      message = 'You do not have permission to perform this action.';
    } else if (error.status === 404) {
      message = 'The requested resource was not found.';
    } else if (error.error?.message) {
      message = error.error.message;
    } else if (error.status >= 500) {
      message = 'Server error. Please try again later.';
    }

    return throwError(() => new Error(message));
  }



  verifyObservation(observationId: string, body: VerifyObservationRequest) {
    // No template literals here to keep parsing & tooling stable
    return this.http.patch<any>(
      this.baseUrl + '/observations/' + observationId + '/verify',
      body
    );
  }


  getReviewQueue(params: { projectId: string; page?: number; size?: number }): Observable<ObservationPage> {
    let httpParams = new HttpParams().set('projectId', params.projectId);

    if (params.page !== undefined) {
      httpParams = httpParams.set('page', String(params.page));
    }
    if (params.size !== undefined) {
      httpParams = httpParams.set('size', String(params.size));
    }

    return this.http.get<any>(
      this.baseUrl + '/observations/review-queue',
      { params: httpParams }
    );
  }
}
