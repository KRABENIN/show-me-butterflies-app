package org.mobutterfly.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mobutterfly.exception.ForbiddenException;
import org.mobutterfly.exception.NotFoundException;
import org.mobutterfly.model.Project;
import org.mobutterfly.model.Site;
import org.mobutterfly.model.Survey;
import org.mobutterfly.model.User;
import org.mobutterfly.repository.ProjectRepository;
import org.mobutterfly.repository.SiteRepository;
import org.mobutterfly.repository.SurveyRepository;
import org.mobutterfly.repository.UserRepository;
import org.mobutterfly.web.dto.CreateSurveyRequest;
import org.mobutterfly.web.dto.SurveyDto;
import org.mobutterfly.web.dto.UpdateSurveyRequest;
import org.mobutterfly.web.mapper.SurveyMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing surveys.
 * Supports both personal surveys and research project surveys.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SurveyService {

    private final SurveyRepository surveyRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final SiteRepository siteRepository;
    private final GroupService groupService;

    /**
     * Create a new survey or return existing if clientUuid already exists (upsert).
     * Returns a {@link SurveyCreateResult} so callers can distinguish 201 vs 200.
     */
    @Transactional
    public SurveyCreateResult createOrGet(UUID userId, CreateSurveyRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        // Check for existing survey with same clientUuid (idempotency)
        Optional<Survey> existing = surveyRepository.findByClientUuidAndUser_Id(
                request.getClientUuid(), userId);

        if (existing.isPresent()) {
            log.debug("Survey already exists with clientUuid: {}", request.getClientUuid());
            return new SurveyCreateResult(SurveyMapper.toDto(existing.get()), false);
        }

        // Validate project access if provided
        Project project = null;
        if (request.getProjectId() != null) {
            project = projectRepository.findByIdWithGroup(request.getProjectId())
                    .orElseThrow(() -> new NotFoundException("Project not found"));

            // User must be a member of the project's group
            groupService.requireMembership(project.getGroupId(), userId);

            if (!project.getIsActive()) {
                throw new IllegalArgumentException("Cannot create survey for inactive project");
            }
        }

        // Validate site access if provided
        Site site = null;
        if (request.getSiteId() != null) {
            site = siteRepository.findByIdWithGroup(request.getSiteId())
                    .orElseThrow(() -> new NotFoundException("Site not found"));

            // User must be a member of the site's group
            groupService.requireMembership(site.getGroupId(), userId);
        }

        // Build the survey
        Survey survey = Survey.builder()
                .clientUuid(request.getClientUuid())
                .user(user)
                .startedAt(request.getStartedAt())
                .endedAt(request.getEndedAt())
                .lat(request.getLat())
                .lng(request.getLng())
                .locationName(request.getLocationName())
                .notes(request.getNotes())
                .participantsFreeText(request.getParticipantsFreeText())
                // Chunk 2: Site
                .site(site)
                // Chunk 3: Project + Protocol
                .project(project)
                .observersCount(request.getObserversCount())
                .durationMinutes(request.getDurationMinutes())
                .distanceMeters(request.getDistanceMeters())
                .areaSqMeters(request.getAreaSqMeters())
                .tempF(request.getTempF())
                .windMph(request.getWindMph())
                .cloudCoverPct(request.getCloudCoverPct())
                .habitatType(request.getHabitatType())
                .build();

        survey = surveyRepository.save(survey);

        log.info("Survey created: {} by user {} (project: {})",
                survey.getId(), userId,
                project != null ? project.getName() : "personal");

        return new SurveyCreateResult(SurveyMapper.toDto(survey), true);
    }

    /**
     * Find a survey by ID, verifying ownership.
     * This method is used by ObservationService for ownership checks.
     *
     * @param surveyId The survey ID
     * @param userId The user ID (must be the owner)
     * @return The survey entity
     * @throws NotFoundException if survey not found
     * @throws ForbiddenException if user doesn't own the survey
     */
    @Transactional(readOnly = true)
    public Survey findSurveyWithOwnershipCheck(UUID surveyId, UUID userId) {
        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new NotFoundException("Survey not found"));

        if (!survey.getUserId().equals(userId)) {
            throw new ForbiddenException("You don't have access to this survey");
        }

        return survey;
    }

    /**
     * Get a survey by ID or clientUuid (user must own it or be member of project's group).
     * Accepts either a server-assigned UUID or a client-generated clientUuid so that
     * offline-first clients can navigate using the value they generated.
     */
    @Transactional(readOnly = true)
    public SurveyDto getSurvey(UUID userId, String surveyRef) {
        Survey survey = resolveSurvey(surveyRef);
        checkSurveyAccess(survey, userId);
        return SurveyMapper.toDto(survey);
    }

    /**
     * Resolve a survey by its server-assigned UUID or clientUuid.
     * Tries database ID first; falls back to clientUuid lookup.
     */
    public Survey resolveSurvey(String surveyRef) {
        try {
            UUID id = UUID.fromString(surveyRef);
            // Try by database PK first
            Optional<Survey> byId = surveyRepository.findById(id);
            if (byId.isPresent()) {
                return byId.get();
            }
        } catch (IllegalArgumentException ignored) {
            // Not a valid UUID — won't happen in practice but handled gracefully
        }
        // Fall back to clientUuid (the value the frontend generates before syncing)
        return surveyRepository.findByClientUuid(surveyRef)
                .orElseThrow(() -> new NotFoundException("Survey not found"));
    }

    /**
     * Get all surveys for the authenticated user.
     */
    @Transactional(readOnly = true)
    public Page<SurveyDto> getUserSurveys(UUID userId, Pageable pageable) {
        return surveyRepository.findByUser_IdOrderByStartedAtDesc(userId, pageable)
                .map(SurveyMapper::toDto);
    }

    /**
     * Update a survey (accepts database UUID or clientUuid).
     */
    @Transactional
    public SurveyDto updateSurvey(UUID userId, String surveyRef, UpdateSurveyRequest request) {
        Survey survey = resolveSurvey(surveyRef);

        // Must own the survey to update it
        if (!survey.getUserId().equals(userId)) {
            throw new ForbiddenException("You can only update your own surveys");
        }

        // Update basic fields
        if (request.getStartedAt() != null) {
            survey.setStartedAt(request.getStartedAt());
        }
        if (request.getEndedAt() != null) {
            survey.setEndedAt(request.getEndedAt());
        }
        if (request.getLat() != null) {
            survey.setLat(request.getLat());
        }
        if (request.getLng() != null) {
            survey.setLng(request.getLng());
        }
        if (request.getLocationName() != null) {
            survey.setLocationName(request.getLocationName());
        }
        if (request.getNotes() != null) {
            survey.setNotes(request.getNotes());
        }
        if (request.getParticipantsFreeText() != null) {
            survey.setParticipantsFreeText(request.getParticipantsFreeText());
        }

        // Update site if provided
        if (request.getSiteId() != null) {
            Site site = siteRepository.findByIdWithGroup(request.getSiteId())
                    .orElseThrow(() -> new NotFoundException("Site not found"));
            groupService.requireMembership(site.getGroupId(), userId);
            survey.setSite(site);
        }

        // Update protocol fields
        if (request.getObserversCount() != null) {
            survey.setObserversCount(request.getObserversCount());
        }
        if (request.getDurationMinutes() != null) {
            survey.setDurationMinutes(request.getDurationMinutes());
        }
        if (request.getDistanceMeters() != null) {
            survey.setDistanceMeters(request.getDistanceMeters());
        }
        if (request.getAreaSqMeters() != null) {
            survey.setAreaSqMeters(request.getAreaSqMeters());
        }

        // Update weather fields
        if (request.getTempF() != null) {
            survey.setTempF(request.getTempF());
        }
        if (request.getWindMph() != null) {
            survey.setWindMph(request.getWindMph());
        }
        if (request.getCloudCoverPct() != null) {
            survey.setCloudCoverPct(request.getCloudCoverPct());
        }

        // Update habitat
        if (request.getHabitatType() != null) {
            survey.setHabitatType(request.getHabitatType());
        }

        survey = surveyRepository.save(survey);

        log.info("Survey {} updated by user {}", survey.getId(), userId);

        return SurveyMapper.toDto(survey);
    }

    /**
     * Close a survey (accepts database UUID or clientUuid).
     */
    @Transactional
    public SurveyDto closeSurvey(UUID userId, String surveyRef) {
        Survey survey = resolveSurvey(surveyRef);

        if (!survey.getUserId().equals(userId)) {
            throw new ForbiddenException("You can only close your own surveys");
        }

        if (survey.getEndedAt() != null) {
            throw new IllegalArgumentException("Survey is already closed");
        }

        survey.setEndedAt(Instant.now());
        survey = surveyRepository.save(survey);

        log.info("Survey {} closed by user {}", survey.getId(), userId);

        return SurveyMapper.toDto(survey);
    }

    /**
     * Delete a survey (accepts database UUID or clientUuid).
     */
    @Transactional
    public void deleteSurvey(UUID userId, String surveyRef) {
        Survey survey = resolveSurvey(surveyRef);

        if (!survey.getUserId().equals(userId)) {
            throw new ForbiddenException("You can only delete your own surveys");
        }

        UUID id = survey.getId();
        surveyRepository.delete(survey);

        log.info("Survey {} deleted by user {}", id, userId);
    }

    /**
     * Check if user has access to view a survey.
     * User can access if they own the survey OR are a member of the project's group.
     */
    private void checkSurveyAccess(Survey survey, UUID userId) {
        // Owner always has access
        if (survey.getUserId().equals(userId)) {
            return;
        }

        // If survey is part of a project, group members can view it
        if (survey.getProject() != null) {
            try {
                groupService.requireMembership(survey.getProject().getGroupId(), userId);
                return; // Has group access
            } catch (ForbiddenException e) {
                // Fall through to throw forbidden
            }
        }

        throw new ForbiddenException("You don't have access to this survey");
    }
}