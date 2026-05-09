package org.mobutterfly.web.mapper;

import org.mobutterfly.model.Observation;
import org.mobutterfly.model.Species;
import org.mobutterfly.web.dto.ObservationDto;

/**
 * Mapper for Observation entity to DTO.
 * Note: unresolvedFlagCount is set by services that have repository access.
 */
public class ObservationMapper {

    private ObservationMapper() {}

    public static ObservationDto toDto(Observation o) {
        return toDto(o, null);
    }

    public static ObservationDto toDto(Observation o, Integer unresolvedFlagCount) {
        if (o == null) return null;

        Species s = o.getSpecies();

        return ObservationDto.builder()
                .id(o.getId())
                .clientUuid(o.getClientUuid())
                .surveyId(o.getSurveyId())
                .speciesId(o.getSpeciesId())
                .speciesCommonName(s != null ? s.getCommonName() : null)
                .speciesScientificName(s != null ? s.getScientificName() : null)
                .count(o.getCount())
                .notes(o.getNotes())
                .createdAt(o.getCreatedAt())

                // Chunk 4 enrichment
                .lifeStage(o.getLifeStage())
                .sex(o.getSex())
                .behavior(o.getBehavior())
                .hostPlant(o.getHostPlant())
                .microhabitat(o.getMicrohabitat())
                .confidence(o.getConfidence())

                // Verification
                .verificationStatus(o.getVerificationStatus())
                .verifiedByUserId(o.getVerifiedByUserId())
                .verifiedAt(o.getVerifiedAt())
                .verificationNotes(o.getVerificationNotes())

                .unresolvedFlagCount(unresolvedFlagCount)
                .build();
    }
}
