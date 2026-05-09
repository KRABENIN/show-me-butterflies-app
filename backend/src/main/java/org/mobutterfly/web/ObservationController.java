package org.mobutterfly.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mobutterfly.security.UserPrincipal;
import org.mobutterfly.service.ObservationService;
import org.mobutterfly.web.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for observation endpoints.
 * Owns ALL observation-related routes including survey-scoped ones.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ObservationController {

    private final ObservationService observationService;

    // ========== Survey-scoped Observation Endpoints ==========

    /**
     * Get all observations for a survey (accepts database UUID or clientUuid).
     * GET /api/surveys/{surveyId}/observations
     */
    @GetMapping("/surveys/{surveyId}/observations")
    public ResponseEntity<List<ObservationDto>> getSurveyObservations(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String surveyId) {
        List<ObservationDto> observations = observationService.getSurveyObservations(
                principal.getUserId(), surveyId);
        return ResponseEntity.ok(observations);
    }

    /**
     * Create a new observation in a survey (accepts database UUID or clientUuid).
     * POST /api/surveys/{surveyId}/observations
     */
    @PostMapping("/surveys/{surveyId}/observations")
    public ResponseEntity<ObservationDto> createObservation(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String surveyId,
            @Valid @RequestBody CreateObservationRequest request) {
        ObservationDto observation = observationService.createOrGet(
                principal.getUserId(), surveyId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(observation);
    }

    // ========== User Observation Endpoints ==========

    /**
     * Get paginated observations for the authenticated user, with optional filters.
     * GET /api/observations/my?familyId=&q=&startDate=YYYY-MM-DD&endDate=YYYY-MM-DD
     * NOTE: must be declared BEFORE /{observationId} so the literal "my" is matched first.
     */
    @GetMapping("/observations/my")
    public ResponseEntity<Page<ObservationDto>> getMyObservations(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) Long familyId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        Page<ObservationDto> page = observationService.getMyObservations(
                principal.getUserId(), familyId, q, startDate, endDate, pageable);
        return ResponseEntity.ok(page);
    }

    /**
     * Get observation statistics for the authenticated user.
     * GET /api/observations/my/stats
     */
    @GetMapping("/observations/my/stats")
    public ResponseEntity<ObservationStatsDto> getMyObservationStats(
            @AuthenticationPrincipal UserPrincipal principal) {
        ObservationStatsDto stats = observationService.getMyObservationStats(principal.getUserId());
        return ResponseEntity.ok(stats);
    }

    // ========== Direct Observation Endpoints ==========

    /**
     * Get a single observation by ID.
     * GET /api/observations/{observationId}
     */
    @GetMapping("/observations/{observationId}")
    public ResponseEntity<ObservationDto> getObservation(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID observationId) {
        ObservationDto observation = observationService.getObservation(
                principal.getUserId(), observationId);
        return ResponseEntity.ok(observation);
    }

    /**
     * Update an observation.
     * PUT /api/observations/{observationId}
     */
    @PutMapping("/observations/{observationId}")
    public ResponseEntity<ObservationDto> updateObservation(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID observationId,
            @Valid @RequestBody UpdateObservationRequest request) {
        ObservationDto observation = observationService.updateObservation(
                principal.getUserId(), observationId, request);
        return ResponseEntity.ok(observation);
    }

    /**
     * Delete an observation.
     * DELETE /api/observations/{observationId}
     */
    @DeleteMapping("/observations/{observationId}")
    public ResponseEntity<Void> deleteObservation(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID observationId) {
        observationService.deleteObservation(principal.getUserId(), observationId);
        return ResponseEntity.noContent().build();
    }

    // ========== Chunk 4: Verification Endpoints (REVIEWER/ADMIN) ==========

    /**
     * Verify an observation (set status to VERIFIED, REJECTED, or NEEDS_INFO).
     * PATCH /api/observations/{observationId}/verify
     */
    @PatchMapping("/observations/{observationId}/verify")
    public ResponseEntity<ObservationDto> verifyObservation(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID observationId,
            @Valid @RequestBody VerifyObservationRequest request) {
        ObservationDto observation = observationService.verifyObservation(
                principal.getUserId(), observationId, request);
        return ResponseEntity.ok(observation);
    }

    /**
     * Get review queue for a project (unreviewed + needs_info observations).
     * GET /api/projects/{projectId}/review-queue
     */
    @GetMapping("/projects/{projectId}/review-queue")
    public ResponseEntity<Page<ObservationDto>> getReviewQueue(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID projectId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ObservationDto> queue = observationService.getReviewQueue(
                principal.getUserId(), projectId, pageable);
        return ResponseEntity.ok(queue);
    }

    /**
     * Alias: GET /api/observations/review-queue?projectId={uuid}
     * Frontend calls this URL; delegates to the same service method as the path-param variant.
     * NOTE: Must appear before /{observationId} so the literal "review-queue" is matched first.
     */
    @GetMapping("/observations/review-queue")
    public ResponseEntity<Page<ObservationDto>> getReviewQueueAlias(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam UUID projectId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<ObservationDto> queue = observationService.getReviewQueue(
                principal.getUserId(), projectId, pageable);
        return ResponseEntity.ok(queue);
    }

    // ========== Flag Endpoints ==========

    /**
     * Get flags for an observation.
     * GET /api/observations/{observationId}/flags
     */
    @GetMapping("/observations/{observationId}/flags")
    public ResponseEntity<List<ObservationFlagDto>> getObservationFlags(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID observationId) {
        List<ObservationFlagDto> flags = observationService.getObservationFlags(
                principal.getUserId(), observationId);
        return ResponseEntity.ok(flags);
    }

    /**
     * Create a flag on an observation (REVIEWER/ADMIN only).
     * POST /api/observations/{observationId}/flags
     */
    @PostMapping("/observations/{observationId}/flags")
    public ResponseEntity<ObservationFlagDto> createFlag(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID observationId,
            @Valid @RequestBody CreateFlagRequest request) {
        ObservationFlagDto flag = observationService.createFlag(
                principal.getUserId(), observationId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(flag);
    }

    /**
     * Resolve a flag (REVIEWER/ADMIN only).
     * POST /api/flags/{flagId}/resolve
     */
    @PostMapping("/flags/{flagId}/resolve")
    public ResponseEntity<ObservationFlagDto> resolveFlag(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID flagId,
            @RequestParam(required = false) String note) {
        ObservationFlagDto flag = observationService.resolveFlag(
                principal.getUserId(), flagId, note);
        return ResponseEntity.ok(flag);
    }
}
