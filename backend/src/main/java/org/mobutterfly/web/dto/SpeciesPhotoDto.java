package org.mobutterfly.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for species photos from iNaturalist.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpeciesPhotoDto {
    private String url;
    private String attribution;
    private String license;
    private String source;
}
