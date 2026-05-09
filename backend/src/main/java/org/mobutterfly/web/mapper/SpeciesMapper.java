package org.mobutterfly.web.mapper;

import org.mobutterfly.model.Species;
import org.mobutterfly.web.dto.SpeciesDto;

import java.util.UUID;

public final class SpeciesMapper {
    private SpeciesMapper() {}

    public static SpeciesDto toDto(Species s) {
        Long famId = null;
        String famName = null;
        String famCommon = null;

        if (s.getFamily() != null) {
            // Accept either Integer or Long at compile time
            Number idNum = s.getFamily().getId(); // Long or Integer both extend Number
            famId = (idNum != null) ? idNum.longValue() : null;

            famName = s.getFamily().getFamilyName();
            famCommon = s.getFamily().getCommonName();
        }

        // Parent species ID (null for normal species rows)
        UUID parentId = null;
        if (s.getParentSpecies() != null) {
            parentId = s.getParentSpecies().getId();
        }

        return SpeciesDto.builder()
                .id(s.getId())
                .commonName(s.getCommonName())
                .scientificName(s.getScientificName())
                .conservationStatus(s.getConservationStatus() != null ? s.getConservationStatus().name() : null)
                .speciesOfGreatestConcern(Boolean.TRUE.equals(s.getSpeciesOfGreatestConcern()))
                .wingspanMinMm(s.getWingspanMinMm())
                .wingspanMaxMm(s.getWingspanMaxMm())
                .flightPeriodStart(s.getFlightPeriodStart())
                .flightPeriodEnd(s.getFlightPeriodEnd())
                .broodsPerYear(s.getBroodsPerYear() == null ? null : s.getBroodsPerYear().intValue())
                .familyId(famId)
                .familyName(famName)
                .familyCommonName(famCommon)
                .createdAt(s.getCreatedAt())
                .isPlaceholder(Boolean.TRUE.equals(s.getIsPlaceholder()))
                .isMorph(Boolean.TRUE.equals(s.getIsMorph()))
                .parentSpeciesId(parentId)
                .morphType(s.getMorphType())
                .build();
    }
}