package org.mobutterfly.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * DTO for Survey entity including protocol fields.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SurveyDto {

    private UUID id;
    private String clientUuid;
    private UUID userId;
    private Instant startedAt;
    private Instant endedAt;
    private BigDecimal lat;
    private BigDecimal lng;
    private String locationName;
    private String notes;
    private Instant createdAt;

    // Site info (Chunk 2)
    private UUID siteId;
    private String siteName;

    // Project info (Chunk 3)
    private UUID projectId;
    private String projectName;
    private UUID groupId;
    private String groupName;

    // Protocol fields (Chunk 3)
    private Integer observersCount;
    private Integer durationMinutes;
    private Integer distanceMeters;
    private Integer areaSqMeters;
    private String participantsFreeText;

    // Weather fields
    private BigDecimal tempF;
    private BigDecimal windMph;
    private Integer cloudCoverPct;

    // Habitat
    private String habitatType;

    // Computed fields  (named 'open'/'researchSurvey' so Jackson serialises them without the 'is' prefix)
    private Boolean open;
    private Boolean researchSurvey;
    private Integer observationCount;
}
