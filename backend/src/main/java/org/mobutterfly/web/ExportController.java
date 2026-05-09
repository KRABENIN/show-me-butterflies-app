package org.mobutterfly.web;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mobutterfly.security.UserPrincipal;
import org.mobutterfly.service.ExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Controller for data export functionality.
 * Supports CSV and JSON formats for surveys and observations.
 * Uses StreamingResponseBody for memory-efficient streaming.
 */
@Slf4j
@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
public class ExportController {

    private final ExportService exportService;

    /**
     * Export a single survey with its observations.
     * User must own the survey OR be a member of the survey's project group.
     * GET /api/export/surveys/{surveyId}?format=csv|json
     */
    @GetMapping("/surveys/{surveyId}")
    public ResponseEntity<StreamingResponseBody> exportSurvey(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID surveyId,
            @RequestParam(defaultValue = "csv") String format) {
        
        log.info("Export survey {} as {} for user {}", surveyId, format, principal.getUserId());
        
        String filename = generateFilename("survey-" + surveyId.toString().substring(0, 8), format);
        
        StreamingResponseBody stream = outputStream -> 
            exportService.streamSurveyExport(principal.getUserId(), surveyId, format, outputStream);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(getMediaType(format))
                .body(stream);
    }

    /**
     * Export all surveys for the authenticated user.
     * GET /api/export/my-surveys?format=csv|json
     */
    @GetMapping("/my-surveys")
    public ResponseEntity<StreamingResponseBody> exportMySurveys(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "csv") String format) {
        
        log.info("Export all surveys as {} for user {}", format, principal.getUserId());
        
        String filename = generateFilename("my-surveys", format);
        
        StreamingResponseBody stream = outputStream -> 
            exportService.streamUserSurveysExport(principal.getUserId(), format, outputStream);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(getMediaType(format))
                .body(stream);
    }

    /**
     * Export all surveys for a project.
     * User must be a member of the project's group.
     * GET /api/export/projects/{projectId}?format=csv|json
     */
    @GetMapping("/projects/{projectId}")
    public ResponseEntity<StreamingResponseBody> exportProjectSurveys(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID projectId,
            @RequestParam(defaultValue = "csv") String format) {
        
        log.info("Export project {} surveys as {} for user {}", projectId, format, principal.getUserId());
        
        String filename = generateFilename("project-" + projectId.toString().substring(0, 8), format);
        
        StreamingResponseBody stream = outputStream -> 
            exportService.streamProjectExport(principal.getUserId(), projectId, format, outputStream);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(getMediaType(format))
                .body(stream);
    }

    /**
     * Export observations with optional media URLs.
     * Can filter by surveyId or projectId.
     * GET /api/export/observations?surveyId=X&projectId=Y&includeMedia=true&format=csv|json
     */
    @GetMapping("/observations")
    public ResponseEntity<StreamingResponseBody> exportObservations(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) UUID surveyId,
            @RequestParam(required = false) UUID projectId,
            @RequestParam(defaultValue = "false") boolean includeMedia,
            @RequestParam(defaultValue = "csv") String format) {
        
        log.info("Export observations surveyId={} projectId={} includeMedia={} format={} for user {}", 
                 surveyId, projectId, includeMedia, format, principal.getUserId());
        
        String prefix = surveyId != null ? "obs-survey-" + surveyId.toString().substring(0, 8) :
                        projectId != null ? "obs-project-" + projectId.toString().substring(0, 8) :
                        "my-observations";
        String filename = generateFilename(prefix, format);
        
        StreamingResponseBody stream = outputStream -> 
            exportService.streamObservationsExport(
                    principal.getUserId(), surveyId, projectId, includeMedia, format, outputStream);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(getMediaType(format))
                .body(stream);
    }

    // ========== Helper Methods ==========

    private String generateFilename(String prefix, String format) {
        String date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        String extension = switch (format.toLowerCase()) {
            case "json" -> "json";
            case "docx" -> "docx";
            case "pdf" -> "pdf";
            default -> "csv";
        };
        return prefix + "-" + date + "." + extension;
    }

    private MediaType getMediaType(String format) {
        return switch (format.toLowerCase()) {
            case "json" -> MediaType.APPLICATION_JSON;
            case "docx" -> MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            case "pdf" -> MediaType.APPLICATION_PDF;
            default -> MediaType.parseMediaType("text/csv");
        };
    }
}
