package org.mobutterfly.web.dto.analytics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Summary analytics DTO for dashboard display.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsSummaryDto {

    private Long totalSurveys;
    private Long totalObservations;
    private Long totalIndividuals;
    private Long uniqueSpeciesCount;
    private Long flaggedObservationsCount;
    
    // Media counts (only populated if includeMediaCounts=true)
    private Long observationsWithMediaCount;
    private Long mediaFilesCount;
    
    // Date range applied
    private String startDate;
    private String endDate;
}
