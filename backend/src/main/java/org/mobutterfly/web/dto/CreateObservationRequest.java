package org.mobutterfly.web.dto;

import jakarta.validation.constraints.*;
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
public class CreateObservationRequest {

    @NotBlank(message = "Client UUID is required")
    @Size(max = 36, message = "Client UUID must be at most 36 characters")
    private String clientUuid;

    @NotNull(message = "Species ID is required")
    private UUID speciesId;

    @NotNull(message = "Count is required")
    @Min(value = 1, message = "Count must be at least 1")
    private Integer count;

    @Size(max = 2000, message = "Notes must be at most 2000 characters")
    private String notes;

    /**
     * When the observation was made. Defaults to now() if omitted.
     */
    private Instant observedAt;

    // Chunk 4: Enrichment fields (all optional)
    
    @Pattern(regexp = "^(EGG|LARVA|PUPA|ADULT|UNKNOWN)$", message = "Invalid life stage")
    private String lifeStage;

    @Pattern(regexp = "^(MALE|FEMALE|UNKNOWN)$", message = "Invalid sex")
    private String sex;

    @Size(max = 255, message = "Behavior must be at most 255 characters")
    private String behavior;

    @Size(max = 255, message = "Host plant must be at most 255 characters")
    private String hostPlant;

    @Size(max = 255, message = "Microhabitat must be at most 255 characters")
    private String microhabitat;

    @Pattern(regexp = "^(LOW|MEDIUM|HIGH)$", message = "Invalid confidence level")
    private String confidence;
}
