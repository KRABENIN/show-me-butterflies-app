package org.mobutterfly.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Summary statistics for the authenticated user's observations.
 * Matches the frontend ObservationStats interface.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ObservationStatsDto {
    private long totalObservations;
    private long uniqueSpecies;
}
