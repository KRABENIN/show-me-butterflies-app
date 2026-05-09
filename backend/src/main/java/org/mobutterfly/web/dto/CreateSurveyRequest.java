package org.mobutterfly.web.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Request DTO for creating a new survey.
 * Supports both personal surveys (no project) and research surveys (with project).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSurveyRequest {

    /**
     * Client-generated UUID for offline sync deduplication.
     */
    @NotBlank(message = "Client UUID is required")
    @Size(max = 36, message = "Client UUID must be at most 36 characters")
    private String clientUuid;

    @NotNull(message = "Start time is required")
    private Instant startedAt;

    private Instant endedAt;

    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private BigDecimal lat;

    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private BigDecimal lng;

    @Size(max = 255, message = "Location name must be at most 255 characters")
    private String locationName;

    @Size(max = 5000, message = "Notes must be at most 5000 characters")
    private String notes;

    // ========== Site (Chunk 2) ==========

    /**
     * Optional site ID - if provided, lat/lng can be inherited from site.
     */
    private UUID siteId;

    // ========== Research Mode (Chunk 3) ==========

    /**
     * Project ID - if provided, this becomes a research survey.
     * When set, the user must be a member of the project's group.
     */
    private UUID projectId;

    // ========== Protocol Fields (Chunk 3) ==========

    @Min(value = 1, message = "Observers count must be at least 1")
    private Integer observersCount;

    @Size(max = 5000, message = "Participants text must be at most 5000 characters")
    private String participantsFreeText;

    @Min(value = 0, message = "Duration must be non-negative")
    private Integer durationMinutes;

    @Min(value = 0, message = "Distance must be non-negative")
    private Integer distanceMeters;

    @Min(value = 0, message = "Area must be non-negative")
    private Integer areaSqMeters;

    // ========== Weather Fields ==========

    private BigDecimal tempF;

    @Min(value = 0, message = "Wind speed must be non-negative")
    private BigDecimal windMph;

    @Min(value = 0, message = "Cloud cover must be between 0 and 100")
    @Max(value = 100, message = "Cloud cover must be between 0 and 100")
    private Integer cloudCoverPct;

    // ========== Habitat ==========

    @Size(max = 100, message = "Habitat type must be at most 100 characters")
    private String habitatType;
}
