package org.mobutterfly.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Flattened DTO for observation exports.
 * Combines observation data with denormalized survey, project, site, and group info.
 * Suitable for CSV export where each row is one observation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ObservationExportDto {

    // ========== Observation Fields ==========
    private UUID observationId;
    private String observationClientUuid;
    private UUID speciesId;
    private String speciesCommonName;
    private String speciesScientificName;
    private Integer count;
    private String observationNotes;
    private Instant observationCreatedAt;

    // Enrichment fields
    private String lifeStage;
    private String sex;
    private String behavior;
    private String hostPlant;
    private String microhabitat;
    private String confidence;

    // Verification fields
    private String verificationStatus;
    private UUID verifiedByUserId;
    private Instant verifiedAt;
    private String verificationNotes;

    // ========== Survey Fields (denormalized) ==========
    private UUID surveyId;
    private String surveyClientUuid;
    private Instant surveyStartedAt;
    private Instant surveyEndedAt;
    private BigDecimal surveyLat;
    private BigDecimal surveyLng;
    private String surveyLocationName;
    private String surveyNotes;

    // Protocol fields
    private Integer observersCount;
    private Integer durationMinutes;
    private Integer distanceMeters;
    private Integer areaSqMeters;
    private BigDecimal tempF;
    private BigDecimal windMph;
    private Integer cloudCoverPct;
    private String habitatType;

    // ========== Project/Site/Group Fields ==========
    private UUID projectId;
    private String projectName;
    private UUID siteId;
    private String siteName;
    private UUID groupId;
    private String groupName;

    // ========== Observer Info ==========
    private UUID observerUserId;
    private String observerEmail;

    // ========== Media ==========
    private String mediaUrls;  // Semicolon-separated list of media URLs
}
