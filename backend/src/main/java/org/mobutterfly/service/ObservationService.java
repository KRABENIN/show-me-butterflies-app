package org.mobutterfly.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mobutterfly.exception.ForbiddenException;
import org.mobutterfly.exception.NotFoundException;
import org.mobutterfly.model.Observation;
import org.mobutterfly.model.ObservationFlag;
import org.mobutterfly.model.Project;
import org.mobutterfly.model.Species;
import org.mobutterfly.model.Survey;
import org.mobutterfly.repository.ObservationFlagRepository;
import org.mobutterfly.repository.ObservationRepository;
import org.mobutterfly.repository.ProjectRepository;
import org.mobutterfly.repository.SpeciesRepository;
import org.mobutterfly.repository.SurveyRepository;
import org.mobutterfly.web.dto.CreateFlagRequest;
import org.mobutterfly.web.dto.CreateObservationRequest;
import org.mobutterfly.web.dto.ObservationDto;
import org.mobutterfly.web.dto.ObservationFlagDto;
import org.mobutterfly.web.dto.ObservationStatsDto;
import org.mobutterfly.web.dto.UpdateObservationRequest;
import org.mobutterfly.web.dto.VerifyObservationRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing observations.
 * Includes enrichment fields and verification workflow (Chunk 4).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ObservationService {

    private final ObservationRepository observationRepository;
    private final ObservationFlagRepository flagRepository;
    private final SurveyRepository surveyRepository;
    private final SpeciesRepository speciesRepository;
    private final ProjectRepository projectRepository;
    private final GroupService groupService;

    /**
     * Create or get existing observation (upsert based on clientUuid).
     * Accepts database UUID or clientUuid for surveyRef.
     */
    @Transactional
    public ObservationDto createOrGet(UUID userId, String surveyRef, CreateObservationRequest request) {
        Survey survey = resolveSurvey(surveyRef);

        // Verify ownership
        if (!survey.getUserId().equals(userId)) {
            throw new ForbiddenException("You can only add observations to your own surveys");
        }

        // Check for existing (idempotency)
        Optional<Observation> existing = observationRepository.findByClientUuidAndSurvey_Id(
                request.getClientUuid(), survey.getId());
        if (existing.isPresent()) {
            log.debug("Observation already exists with clientUuid: {}", request.getClientUuid());
            return toDto(existing.get());
        }

        Species species = speciesRepository.findById(request.getSpeciesId())
                .orElseThrow(() -> new NotFoundException("Species not found"));

        Observation observation = Observation.builder()
                .clientUuid(request.getClientUuid())
                .survey(survey)
                .species(species)
                .count(request.getCount())
                .notes(request.getNotes())
                .observedAt(request.getObservedAt() != null ? request.getObservedAt() : java.time.Instant.now())
                // Chunk 4: Enrichment fields
                .lifeStage(request.getLifeStage())
                .sex(request.getSex())
                .behavior(request.getBehavior())
                .hostPlant(request.getHostPlant())
                .microhabitat(request.getMicrohabitat())
                .confidence(request.getConfidence())
                .verificationStatus(Observation.STATUS_UNREVIEWED)
                .build();

        observation = observationRepository.save(observation);
        log.info("Observation created: {} for survey {}", observation.getId(), survey.getId());

        return toDto(observation);
    }

    /**
     * Get observations for a survey (accepts database UUID or clientUuid).
     */
    @Transactional(readOnly = true)
    public List<ObservationDto> getSurveyObservations(UUID userId, String surveyRef) {
        Survey survey = resolveSurvey(surveyRef);
        checkSurveyAccess(survey, userId);
        return observationRepository.findBySurvey_IdOrderByCreatedAtAsc(survey.getId()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get paginated observations for the authenticated user, with optional filters.
     *
     * @param userId    authenticated user's ID
     * @param familyId  optional butterfly family ID filter
     * @param q         optional search query (matches common or scientific name)
     * @param startDate optional start date in YYYY-MM-DD format (inclusive)
     * @param endDate   optional end date in YYYY-MM-DD format (exclusive — day after end)
     * @param pageable  pagination/sort settings
     */
    @Transactional(readOnly = true)
    public Page<ObservationDto> getMyObservations(
            UUID userId, Long familyId, String q, String startDate, String endDate,
            Pageable pageable) {

        boolean hasFilter = familyId != null || (q != null && !q.isBlank())
                || startDate != null || endDate != null;

        if (!hasFilter) {
            return observationRepository.findByUserId(userId, pageable).map(this::toDto);
        }

        Instant startInstant = null;
        Instant endInstant = null;
        try {
            if (startDate != null && !startDate.isBlank()) {
                startInstant = LocalDate.parse(startDate).atStartOfDay(ZoneOffset.UTC).toInstant();
            }
            if (endDate != null && !endDate.isBlank()) {
                // endDate is inclusive from the user's perspective, so add one day
                endInstant = LocalDate.parse(endDate).plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
            }
        } catch (Exception e) {
            log.warn("Invalid date filter param: startDate={}, endDate={}", startDate, endDate);
        }

        String qParam = (q != null && !q.isBlank()) ? q.trim() : null;
        return observationRepository.findByUserIdFiltered(
                userId, familyId, qParam, startInstant, endInstant, pageable).map(this::toDto);
    }

    /**
     * Get observation statistics for the authenticated user.
     */
    @Transactional(readOnly = true)
    public ObservationStatsDto getMyObservationStats(UUID userId) {
        long total = observationRepository.countBySurvey_User_Id(userId);
        long unique = observationRepository.countUniqueSpeciesByUserId(userId);
        return ObservationStatsDto.builder()
                .totalObservations(total)
                .uniqueSpecies(unique)
                .build();
    }

    /**
     * Get a single observation.
     */
    @Transactional(readOnly = true)
    public ObservationDto getObservation(UUID userId, UUID observationId) {
        Observation observation = observationRepository.findByIdWithSurveyAndSpecies(observationId)
                .orElseThrow(() -> new NotFoundException("Observation not found"));

        checkSurveyAccess(observation.getSurvey(), userId);

        return toDto(observation);
    }

    /**
     * Update an observation (owner only, enrichment fields).
     */
    @Transactional
    public ObservationDto updateObservation(UUID userId, UUID observationId, UpdateObservationRequest request) {
        Observation observation = observationRepository.findByIdWithSurveyAndSpecies(observationId)
                .orElseThrow(() -> new NotFoundException("Observation not found"));

        if (!observation.getSurvey().getUserId().equals(userId)) {
            throw new ForbiddenException("You can only update your own observations");
        }

        if (request.getSpeciesId() != null) {
            Species species = speciesRepository.findById(request.getSpeciesId())
                    .orElseThrow(() -> new NotFoundException("Species not found"));
            observation.setSpecies(species);
        }
        if (request.getCount() != null) {
            observation.setCount(request.getCount());
        }
        if (request.getNotes() != null) {
            observation.setNotes(request.getNotes());
        }
        if (request.getObservedAt() != null) {
            observation.setObservedAt(request.getObservedAt());
        }
        // Enrichment fields
        if (request.getLifeStage() != null) {
            observation.setLifeStage(request.getLifeStage());
        }
        if (request.getSex() != null) {
            observation.setSex(request.getSex());
        }
        if (request.getBehavior() != null) {
            observation.setBehavior(request.getBehavior());
        }
        if (request.getHostPlant() != null) {
            observation.setHostPlant(request.getHostPlant());
        }
        if (request.getMicrohabitat() != null) {
            observation.setMicrohabitat(request.getMicrohabitat());
        }
        if (request.getConfidence() != null) {
            observation.setConfidence(request.getConfidence());
        }

        // If observation was verified, updating resets to UNREVIEWED
        if (observation.isVerified()) {
            observation.setVerificationStatus(Observation.STATUS_UNREVIEWED);
            observation.setVerifiedByUserId(null);
            observation.setVerifiedAt(null);
            log.info("Observation {} reset to UNREVIEWED after edit", observationId);
        }

        observation = observationRepository.save(observation);
        log.info("Observation {} updated by user {}", observationId, userId);

        return toDto(observation);
    }

    /**
     * Delete an observation (owner only).
     */
    @Transactional
    public void deleteObservation(UUID userId, UUID observationId) {
        Observation observation = observationRepository.findById(observationId)
                .orElseThrow(() -> new NotFoundException("Observation not found"));

        if (!observation.getSurvey().getUserId().equals(userId)) {
            throw new ForbiddenException("You can only delete your own observations");
        }

        observationRepository.delete(observation);
        log.info("Observation {} deleted by user {}", observationId, userId);
    }

    // ========== Chunk 4: Verification Methods (REVIEWER/ADMIN) ==========

    /**
     * Verify an observation (set status to VERIFIED, REJECTED, or NEEDS_INFO).
     * Requires REVIEWER or ADMIN role in the project's group.
     */
    @Transactional
    public ObservationDto verifyObservation(UUID reviewerId, UUID observationId, VerifyObservationRequest request) {
        Observation observation = observationRepository.findByIdWithSurveyAndSpecies(observationId)
                .orElseThrow(() -> new NotFoundException("Observation not found"));

        // Must be part of a research project to verify
        if (observation.getSurvey().getProject() == null) {
            throw new IllegalArgumentException("Cannot verify observations from personal surveys");
        }

        // Verify reviewer has permission
        UUID groupId = observation.getSurvey().getProject().getGroupId();
        groupService.requireReviewer(groupId, reviewerId);

        observation.setVerificationStatus(request.getStatus());
        observation.setVerifiedByUserId(reviewerId);
        observation.setVerifiedAt(Instant.now());
        observation.setVerificationNotes(request.getNotes());

        observation = observationRepository.save(observation);
        log.info("Observation {} verified as {} by reviewer {}", observationId, request.getStatus(), reviewerId);

        return toDto(observation);
    }

    /**
     * Get review queue for a project (unreviewed + needs_info observations).
     */
    @Transactional(readOnly = true)
    public Page<ObservationDto> getReviewQueue(UUID userId, UUID projectId, Pageable pageable) {
        Project project = projectRepository.findByIdWithGroup(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found"));
        
        // Verify user is reviewer for the project's group
        groupService.requireReviewer(project.getGroupId(), userId);

        return observationRepository.findReviewQueueByProjectId(projectId, pageable)
                .map(this::toDto);
    }

    /**
     * Create a flag on an observation.
     */
    @Transactional
    public ObservationFlagDto createFlag(UUID userId, UUID observationId, CreateFlagRequest request) {
        Observation observation = observationRepository.findByIdWithSurveyAndSpecies(observationId)
                .orElseThrow(() -> new NotFoundException("Observation not found"));

        // Must be part of a research project to flag
        if (observation.getSurvey().getProject() == null) {
            throw new IllegalArgumentException("Cannot flag observations from personal surveys");
        }

        // Verify user is reviewer
        UUID groupId = observation.getSurvey().getProject().getGroupId();
        groupService.requireReviewer(groupId, userId);

        ObservationFlag flag = ObservationFlag.builder()
                .observation(observation)
                .flaggedByUserId(userId)
                .reason(request.getReason())
                .note(request.getNote())
                .build();

        flag = flagRepository.save(flag);
        log.info("Flag {} created on observation {} by user {}", flag.getId(), observationId, userId);

        // Update observation status to NEEDS_INFO
        observation.setVerificationStatus(Observation.STATUS_NEEDS_INFO);
        observationRepository.save(observation);

        return toFlagDto(flag);
    }

    /**
     * Get flags for an observation.
     */
    @Transactional(readOnly = true)
    public List<ObservationFlagDto> getObservationFlags(UUID userId, UUID observationId) {
        Observation observation = observationRepository.findById(observationId)
                .orElseThrow(() -> new NotFoundException("Observation not found"));

        checkSurveyAccess(observation.getSurvey(), userId);

        return flagRepository.findByObservation_IdOrderByCreatedAtDesc(observationId).stream()
                .map(this::toFlagDto)
                .collect(Collectors.toList());
    }

    /**
     * Resolve a flag.
     */
    @Transactional
    public ObservationFlagDto resolveFlag(UUID userId, UUID flagId, String resolutionNote) {
        ObservationFlag flag = flagRepository.findById(flagId)
                .orElseThrow(() -> new NotFoundException("Flag not found"));

        Observation observation = flag.getObservation();
        if (observation.getSurvey().getProject() == null) {
            throw new IllegalArgumentException("Cannot resolve flags on personal survey observations");
        }

        UUID groupId = observation.getSurvey().getProject().getGroupId();
        groupService.requireReviewer(groupId, userId);

        flag.setResolvedAt(Instant.now());
        flag.setResolvedByUserId(userId);
        flag.setResolutionNote(resolutionNote);

        flag = flagRepository.save(flag);
        log.info("Flag {} resolved by user {}", flagId, userId);

        return toFlagDto(flag);
    }

    // ========== Helper Methods ==========

    /**
     * Resolve a survey by its server-assigned UUID or clientUuid.
     * Tries database PK first; falls back to clientUuid lookup.
     * Mirrors SurveyService.resolveSurvey to keep ObservationService self-contained.
     */
    private Survey resolveSurvey(String surveyRef) {
        try {
            UUID id = UUID.fromString(surveyRef);
            Optional<Survey> byId = surveyRepository.findById(id);
            if (byId.isPresent()) {
                return byId.get();
            }
        } catch (IllegalArgumentException ignored) {
            // Not a valid UUID format — fall through to clientUuid lookup
        }
        return surveyRepository.findByClientUuid(surveyRef)
                .orElseThrow(() -> new NotFoundException("Survey not found"));
    }

    private void checkSurveyAccess(Survey survey, UUID userId) {
        if (survey.getUserId().equals(userId)) {
            return;
        }
        if (survey.getProject() != null) {
            try {
                groupService.requireMembership(survey.getProject().getGroupId(), userId);
                return;
            } catch (ForbiddenException e) {
                // Fall through
            }
        }
        throw new ForbiddenException("You don't have access to this survey");
    }

    private ObservationDto toDto(Observation o) {
        long unresolvedFlags = 0;
        try {
            unresolvedFlags = flagRepository.countByObservation_IdAndResolvedAtIsNull(o.getId());
        } catch (Exception e) {
            // Ignore if flag count fails
        }

        // Species / family data
        Species species = o.getSpecies();
        org.mobutterfly.model.ButterflyFamily family = (species != null) ? species.getFamily() : null;

        // Survey / site / project data
        Survey survey = o.getSurvey();
        org.mobutterfly.model.Site site = (survey != null) ? survey.getSite() : null;
        org.mobutterfly.model.Project project = (survey != null) ? survey.getProject() : null;

        return ObservationDto.builder()
                .id(o.getId())
                .clientUuid(o.getClientUuid())
                .surveyId(o.getSurveyId())
                .speciesId(o.getSpeciesId())
                .speciesCommonName(species != null ? species.getCommonName() : null)
                .speciesScientificName(species != null ? species.getScientificName() : null)
                .count(o.getCount())
                .notes(o.getNotes())
                .observedAt(o.getObservedAt())
                .createdAt(o.getCreatedAt())
                // Enrichment
                .lifeStage(o.getLifeStage())
                .sex(o.getSex())
                .behavior(o.getBehavior())
                .hostPlant(o.getHostPlant())
                .microhabitat(o.getMicrohabitat())
                .confidence(o.getConfidence())
                // Verification
                .verificationStatus(o.getVerificationStatus())
                .verifiedByUserId(o.getVerifiedByUserId())
                .verifiedAt(o.getVerifiedAt())
                .verificationNotes(o.getVerificationNotes())
                .unresolvedFlagCount((int) unresolvedFlags)
                // Extended: family (ButterflyFamily.id is Integer; widen to Long for DTO)
                .familyId(family != null && family.getId() != null ? family.getId().longValue() : null)
                .familyName(family != null ? family.getFamilyName() : null)
                .familyCommonName(family != null ? family.getCommonName() : null)
                // Extended: survey
                .surveyStartedAt(survey != null ? survey.getStartedAt() : null)
                .surveyLocationName(survey != null ? survey.getLocationName() : null)
                // Extended: site
                .siteId(site != null ? site.getId() : null)
                .siteName(site != null ? site.getName() : null)
                // Extended: project
                .projectId(project != null ? project.getId() : null)
                .projectName(project != null ? project.getName() : null)
                .build();
    }

    private ObservationFlagDto toFlagDto(ObservationFlag f) {
        return ObservationFlagDto.builder()
                .id(f.getId())
                .observationId(f.getObservationId())
                .flaggedByUserId(f.getFlaggedByUserId())
                .reason(f.getReason())
                .note(f.getNote())
                .createdAt(f.getCreatedAt())
                .resolvedAt(f.getResolvedAt())
                .resolvedByUserId(f.getResolvedByUserId())
                .resolutionNote(f.getResolutionNote())
                .isResolved(f.isResolved())
                .build();
    }
}
