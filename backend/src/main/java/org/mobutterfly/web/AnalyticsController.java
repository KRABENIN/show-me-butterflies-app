package org.mobutterfly.web;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mobutterfly.security.UserPrincipal;
import org.mobutterfly.service.AnalyticsService;
import org.mobutterfly.web.dto.analytics.AnalyticsSummaryDto;
import org.mobutterfly.web.dto.analytics.AnalyticsTimeseriesDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Controller for dashboard analytics endpoints.
 */
@Slf4j
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    /**
     * Get summary analytics for the authenticated user.
     * GET /api/analytics/my/summary
     */
    @GetMapping("/my/summary")
    public ResponseEntity<AnalyticsSummaryDto> getMySummary(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "false") boolean includeMediaCounts) {
        
        log.info("Analytics my/summary for user {} startDate={} endDate={} includeMedia={}", 
                 principal.getUserId(), startDate, endDate, includeMediaCounts);
        
        AnalyticsSummaryDto summary = analyticsService.getUserSummary(
                principal.getUserId(), startDate, endDate, includeMediaCounts);
        
        return ResponseEntity.ok(summary);
    }

    /**
     * Get timeseries analytics for the authenticated user.
     * GET /api/analytics/my/timeseries
     */
    @GetMapping("/my/timeseries")
    public ResponseEntity<AnalyticsTimeseriesDto> getMyTimeseries(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "day") String bucket) {
        
        log.info("Analytics my/timeseries for user {} startDate={} endDate={} bucket={}", 
                 principal.getUserId(), startDate, endDate, bucket);
        
        AnalyticsTimeseriesDto timeseries = analyticsService.getUserTimeseries(
                principal.getUserId(), startDate, endDate, bucket);
        
        return ResponseEntity.ok(timeseries);
    }

    /**
     * Get summary analytics for a project.
     * User must have access to the project.
     * GET /api/analytics/projects/{projectId}/summary
     */
    @GetMapping("/projects/{projectId}/summary")
    public ResponseEntity<AnalyticsSummaryDto> getProjectSummary(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "false") boolean includeMediaCounts) {
        
        log.info("Analytics project/{}/summary for user {} startDate={} endDate={} includeMedia={}", 
                 projectId, principal.getUserId(), startDate, endDate, includeMediaCounts);
        
        AnalyticsSummaryDto summary = analyticsService.getProjectSummary(
                principal.getUserId(), projectId, startDate, endDate, includeMediaCounts);
        
        return ResponseEntity.ok(summary);
    }

    /**
     * Get timeseries analytics for a project.
     * User must have access to the project.
     * GET /api/analytics/projects/{projectId}/timeseries
     */
    @GetMapping("/projects/{projectId}/timeseries")
    public ResponseEntity<AnalyticsTimeseriesDto> getProjectTimeseries(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "day") String bucket) {
        
        log.info("Analytics project/{}/timeseries for user {} startDate={} endDate={} bucket={}", 
                 projectId, principal.getUserId(), startDate, endDate, bucket);
        
        AnalyticsTimeseriesDto timeseries = analyticsService.getProjectTimeseries(
                principal.getUserId(), projectId, startDate, endDate, bucket);
        
        return ResponseEntity.ok(timeseries);
    }
}
