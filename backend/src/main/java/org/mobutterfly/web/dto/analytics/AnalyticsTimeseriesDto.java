package org.mobutterfly.web.dto.analytics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Timeseries analytics response with bucketed data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsTimeseriesDto {

    private String bucket;  // day, week, or month
    private String startDate;
    private String endDate;
    private List<AnalyticsBucketDto> buckets;
}
