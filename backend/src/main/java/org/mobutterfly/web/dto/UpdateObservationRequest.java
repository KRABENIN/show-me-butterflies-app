package org.mobutterfly.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Request DTO for updating an existing observation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateObservationRequest {

    /**
     * The species being observed (can be changed).
     */
    private UUID speciesId;

    /**
     * Number of individuals observed.
     */
    @Min(value = 1, message = "count must be at least 1")
    private Integer count;

    /**
     * Additional notes about this observation.
     */
    private String notes;

    /**
     * When the observation was made.
     */
    private Instant observedAt;

    // Enrichment fields (all optional)

    /**
     * Life stage of the observed specimen.
     */
    @Pattern(regexp = "^(EGG|LARVA|PUPA|ADULT|UNKNOWN)$", message = "Invalid life stage")
    private String lifeStage;

    /**
     * Sex of the observed specimen.
     */
    @Pattern(regexp = "^(MALE|FEMALE|UNKNOWN)$", message = "Invalid sex")
    private String sex;

    /**
     * Observed behavior of the specimen.
     */
    @Size(max = 255, message = "Behavior must be at most 255 characters")
    private String behavior;

    /**
     * Host plant associated with the observation.
     */
    @Size(max = 255, message = "Host plant must be at most 255 characters")
    private String hostPlant;

    /**
     * Microhabitat where the observation occurred.
     */
    @Size(max = 255, message = "Microhabitat must be at most 255 characters")
    private String microhabitat;

    /**
     * Confidence level of the identification.
     */
    @Pattern(regexp = "^(LOW|MEDIUM|HIGH)$", message = "Invalid confidence level")
    private String confidence;
}
