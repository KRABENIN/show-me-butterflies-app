package org.mobutterfly.web.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class SpeciesDto {
    UUID id;
    String commonName;
    String scientificName;
    String conservationStatus;
    Boolean speciesOfGreatestConcern;
    Integer wingspanMinMm;
    Integer wingspanMaxMm;
    Integer flightPeriodStart;
    Integer flightPeriodEnd;
    Integer broodsPerYear;
    Long familyId;           // Long here
    String familyName;
    String familyCommonName;
    Instant createdAt;

    // Morph / variant fields (added in V21 migration)
    Boolean isPlaceholder;
    Boolean isMorph;
    UUID parentSpeciesId;
    String morphType;
}