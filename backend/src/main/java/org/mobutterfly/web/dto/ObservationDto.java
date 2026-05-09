package org.mobutterfly.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ObservationDto {

    private UUID id;
    private String clientUuid;
    private UUID surveyId;
    private UUID speciesId;
    private String speciesCommonName;
    private String speciesScientificName;
    private Integer count;
    private String notes;
    private Instant observedAt;
    private Instant createdAt;

    // Chunk 4: Enrichment fields
    private String lifeStage;
    private String sex;
    private String behavior;
    private String hostPlant;
    private String microhabitat;
    private String confidence;

    // Chunk 4: Verification fields
    private String verificationStatus;
    private UUID verifiedByUserId;
    private Instant verifiedAt;
    private String verificationNotes;
    
    // Computed
    private Integer unresolvedFlagCount;

    // ========== Enriched / joined fields (for /observations/my list view) ==========

    /** Species family ID */
    private Long familyId;
    /** Scientific family name (e.g. "Papilionidae") */
    private String familyName;
    /** Common family name (e.g. "Swallowtails") */
    private String familyCommonName;

    /** Survey start time */
    private Instant surveyStartedAt;
    /** Survey location name / description */
    private String surveyLocationName;

    /** Site ID if the survey was associated with a monitoring site */
    private UUID siteId;
    /** Site name */
    private String siteName;

    /** Project ID if the survey was part of a research project */
    private UUID projectId;
    /** Project name */
    private String projectName;
}
