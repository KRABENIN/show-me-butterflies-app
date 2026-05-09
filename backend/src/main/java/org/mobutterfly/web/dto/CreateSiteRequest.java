package org.mobutterfly.web.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateSiteRequest {

    @NotBlank(message = "Site name is required")
    @Size(min = 2, max = 255, message = "Site name must be between 2 and 255 characters")
    private String name;

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description;

    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    private BigDecimal lat;

    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    private BigDecimal lng;

    @Size(max = 100, message = "County must be at most 100 characters")
    private String county;

    @Size(max = 100, message = "Habitat type must be at most 100 characters")
    private String habitatType;

    @Size(max = 2000, message = "Access notes must be at most 2000 characters")
    private String accessNotes;

    @Builder.Default
    private Boolean isActive = true;
}
