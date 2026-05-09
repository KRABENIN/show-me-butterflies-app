package org.mobutterfly.web.mapper;

import org.mobutterfly.model.Survey;
import org.mobutterfly.web.dto.SurveyDto;

/**
 * Mapper for Survey entity to/from DTOs.
 */
public class SurveyMapper {

    private SurveyMapper() {
        // Utility class
    }

    /**
     * Convert Survey entity to SurveyDto.
     */
    public static SurveyDto toDto(Survey survey) {
        if (survey == null) {
            return null;
        }

        SurveyDto.SurveyDtoBuilder builder = SurveyDto.builder()
                .id(survey.getId())
                .clientUuid(survey.getClientUuid())
                .userId(survey.getUserId())
                .startedAt(survey.getStartedAt())
                .endedAt(survey.getEndedAt())
                .lat(survey.getLat())
                .lng(survey.getLng())
                .locationName(survey.getLocationName())
                .notes(survey.getNotes())
                .participantsFreeText(survey.getParticipantsFreeText())
                .createdAt(survey.getCreatedAt())
                .open(survey.isOpen())
                .researchSurvey(survey.isResearchSurvey());

        // Site info (Chunk 2)
        if (survey.getSite() != null) {
            builder.siteId(survey.getSite().getId())
                   .siteName(survey.getSite().getName());
        }

        // Project info (Chunk 3)
        if (survey.getProject() != null) {
            builder.projectId(survey.getProject().getId())
                   .projectName(survey.getProject().getName());

            if (survey.getProject().getGroup() != null) {
                builder.groupId(survey.getProject().getGroup().getId())
                       .groupName(survey.getProject().getGroup().getName());
            }
        }

        // Protocol fields (Chunk 3)
        builder.observersCount(survey.getObserversCount())
               .durationMinutes(survey.getDurationMinutes())
               .distanceMeters(survey.getDistanceMeters())
               .areaSqMeters(survey.getAreaSqMeters());

        // Weather fields
        builder.tempF(survey.getTempF())
               .windMph(survey.getWindMph())
               .cloudCoverPct(survey.getCloudCoverPct());

        // Habitat
        builder.habitatType(survey.getHabitatType());

        // Observation count if observations are loaded
        if (survey.getObservations() != null) {
            builder.observationCount(survey.getObservations().size());
        }

        return builder.build();
    }
}