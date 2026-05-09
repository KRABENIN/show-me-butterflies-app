package org.mobutterfly.web.dto.analytics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Single bucket/row in a timeseries analytics response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsBucketDto {

    private String bucketStart;  // ISO date string
    private Long surveysCount;
    private Long observationsCount;
    private Long individualsCount;
    private Long uniqueSpeciesCount;
}
