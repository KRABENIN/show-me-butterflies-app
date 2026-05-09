package org.mobutterfly.web;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mobutterfly.security.UserPrincipal;
import org.mobutterfly.service.SurveyService;
import org.mobutterfly.web.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Controller for survey endpoints.
 * All endpoints require authentication.
 * 
 * NOTE: Observation endpoints are handled by ObservationController.
 */
@RestController
@RequestMapping("/api/surveys")
@RequiredArgsConstructor
public class SurveyController {

    private final SurveyService surveyService;

    /**
     * Create a new survey (or return existing if clientUuid matches).
     * Returns 201 Created for new surveys, 200 OK for duplicates (idempotent).
     * POST /api/surveys
     */
    @PostMapping
    public ResponseEntity<SurveyDto> createSurvey(
            Authentication auth,
            @Valid @RequestBody CreateSurveyRequest request) {
        var result = surveyService.createOrGet(requireUserId(auth), request);
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.survey());
    }

    /**
     * Get all surveys for the authenticated user.
     * GET /api/surveys
     */
    @GetMapping
    public ResponseEntity<Page<SurveyDto>> getMySurveys(
            Authentication auth,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<SurveyDto> surveys = surveyService.getUserSurveys(requireUserId(auth), pageable);
        return ResponseEntity.ok(surveys);
    }

    /**
     * Get a single survey by database UUID or clientUuid.
     * GET /api/surveys/{id}
     */
    @GetMapping("/{surveyId}")
    public ResponseEntity<SurveyDto> getSurvey(
            Authentication auth,
            @PathVariable String surveyId) {
        SurveyDto survey = surveyService.getSurvey(requireUserId(auth), surveyId);
        return ResponseEntity.ok(survey);
    }

    /**
     * Update a survey (database UUID or clientUuid).
     * PUT /api/surveys/{id}
     */
    @PutMapping("/{surveyId}")
    public ResponseEntity<SurveyDto> updateSurvey(
            Authentication auth,
            @PathVariable String surveyId,
            @Valid @RequestBody UpdateSurveyRequest request) {
        SurveyDto survey = surveyService.updateSurvey(requireUserId(auth), surveyId, request);
        return ResponseEntity.ok(survey);
    }

    /**
     * Close a survey (database UUID or clientUuid).
     * POST /api/surveys/{id}/close
     */
    @PostMapping("/{surveyId}/close")
    public ResponseEntity<SurveyDto> closeSurvey(
            Authentication auth,
            @PathVariable String surveyId) {
        SurveyDto survey = surveyService.closeSurvey(requireUserId(auth), surveyId);
        return ResponseEntity.ok(survey);
    }

    /**
     * Delete a survey (database UUID or clientUuid).
     * DELETE /api/surveys/{id}
     */
    @DeleteMapping("/{surveyId}")
    public ResponseEntity<Void> deleteSurvey(
            Authentication auth,
            @PathVariable String surveyId) {
        surveyService.deleteSurvey(requireUserId(auth), surveyId);
        return ResponseEntity.noContent().build();
    }

    private java.util.UUID requireUserId(Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        Object principalObj = auth.getPrincipal();
        if (principalObj instanceof UserPrincipal up) {
            return requireUserId(up);
        }
        // If JwtFilter / tests ever put a different principal type here, we can't derive userId.
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
    }

    private java.util.UUID requireUserId(UserPrincipal principal) {
        if (principal == null || principal.getUserId() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        return principal.getUserId();
    }

}
