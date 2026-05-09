package org.mobutterfly.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mobutterfly.exception.ForbiddenException;
import org.mobutterfly.exception.NotFoundException;
import org.mobutterfly.model.Observation;
import org.mobutterfly.model.ObservationMedia;
import org.mobutterfly.model.Survey;
import org.mobutterfly.repository.ObservationMediaRepository;
import org.mobutterfly.repository.ObservationRepository;
import org.mobutterfly.repository.SurveyRepository;
import org.mobutterfly.web.dto.ObservationExportDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.poi.xwpf.usermodel.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for exporting survey and observation data in CSV and JSON formats.
 * Streams directly to OutputStream for memory efficiency.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExportService {

    private final SurveyRepository surveyRepository;
    private final ObservationRepository observationRepository;
    private final ObservationMediaRepository mediaRepository;
    private final GroupService groupService;
    private final ProjectService projectService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    private final ObjectMapper objectMapper = createObjectMapper();

    private static ObjectMapper createObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        mapper.configure(SerializationFeature.INDENT_OUTPUT, true);
        return mapper;
    }

    // ========== Streaming Export Methods ==========

    /**
     * Stream export of a single survey with observations.
     * Access: owner OR member of survey's project group.
     */
    @Transactional(readOnly = true)
    public void streamSurveyExport(UUID userId, UUID surveyId, String format, OutputStream out) 
            throws IOException {
        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new NotFoundException("Survey not found"));

        validateSurveyAccess(userId, survey);

        List<Observation> observations = observationRepository.findBySurvey_IdOrderByCreatedAtAsc(surveyId);
        List<ObservationExportDto> exportData = observations.stream()
                .map(obs -> toObservationExportDto(obs, survey, false))
                .collect(Collectors.toList());

        writeOutput(exportData, format, out);
    }

    /**
     * Stream export of all surveys for a user.
     */
    @Transactional(readOnly = true)
    public void streamUserSurveysExport(UUID userId, String format, OutputStream out) 
            throws IOException {
        List<Survey> surveys = surveyRepository.findByUser_IdOrderByStartedAtDesc(userId);
        
        List<ObservationExportDto> allExports = surveys.stream()
                .flatMap(survey -> {
                    List<Observation> observations = observationRepository
                            .findBySurvey_IdOrderByCreatedAtAsc(survey.getId());
                    return observations.stream()
                            .map(obs -> toObservationExportDto(obs, survey, false));
                })
                .collect(Collectors.toList());

        writeOutput(allExports, format, out);
    }

    /**
     * Stream export of all surveys for a project.
     * Access: projectService.requireProjectAccess
     */
    @Transactional(readOnly = true)
    public void streamProjectExport(UUID userId, UUID projectId, String format, OutputStream out) 
            throws IOException {
        // Verify user has access to this project
        projectService.requireProjectAccess(projectId, userId);

        List<Survey> surveys = surveyRepository.findByProject_IdOrderByStartedAtDesc(projectId);
        
        List<ObservationExportDto> allExports = surveys.stream()
                .flatMap(survey -> {
                    List<Observation> observations = observationRepository
                            .findBySurvey_IdOrderByCreatedAtAsc(survey.getId());
                    return observations.stream()
                            .map(obs -> toObservationExportDto(obs, survey, false));
                })
                .collect(Collectors.toList());

        writeOutput(allExports, format, out);
    }

    /**
     * Stream export of observations with optional media URLs.
     * Can filter by surveyId or projectId.
     */
    @Transactional(readOnly = true)
    public void streamObservationsExport(UUID userId, UUID surveyId, UUID projectId, 
                                          boolean includeMedia, String format, OutputStream out) 
            throws IOException {
        List<ObservationExportDto> exports;

        if (surveyId != null) {
            // Export single survey's observations
            Survey survey = surveyRepository.findById(surveyId)
                    .orElseThrow(() -> new NotFoundException("Survey not found"));
            validateSurveyAccess(userId, survey);

            List<Observation> observations = observationRepository.findBySurvey_IdOrderByCreatedAtAsc(surveyId);
            exports = observations.stream()
                    .map(obs -> toObservationExportDto(obs, survey, includeMedia))
                    .collect(Collectors.toList());

        } else if (projectId != null) {
            // Export project observations
            projectService.requireProjectAccess(projectId, userId);
            List<Survey> surveys = surveyRepository.findByProject_IdOrderByStartedAtDesc(projectId);
            
            exports = surveys.stream()
                    .flatMap(survey -> {
                        List<Observation> observations = observationRepository
                                .findBySurvey_IdOrderByCreatedAtAsc(survey.getId());
                        return observations.stream()
                                .map(obs -> toObservationExportDto(obs, survey, includeMedia));
                    })
                    .collect(Collectors.toList());
        } else {
            // Export all user's observations
            List<Survey> surveys = surveyRepository.findByUser_IdOrderByStartedAtDesc(userId);
            exports = surveys.stream()
                    .flatMap(survey -> {
                        List<Observation> observations = observationRepository
                                .findBySurvey_IdOrderByCreatedAtAsc(survey.getId());
                        return observations.stream()
                                .map(obs -> toObservationExportDto(obs, survey, includeMedia));
                    })
                    .collect(Collectors.toList());
        }

        writeOutput(exports, format, out);
    }

    // ========== Helper Methods ==========

    /**
     * Validate survey access: owner OR member of project's group.
     */
    private void validateSurveyAccess(UUID userId, Survey survey) {
        // Owner always has access
        if (survey.getUserId().equals(userId)) {
            return;
        }

        // If research survey, check group membership
        if (survey.getProject() != null) {
            try {
                groupService.requireMembership(survey.getProject().getGroupId(), userId);
                return;
            } catch (ForbiddenException e) {
                // Fall through to throw
            }
        }

        throw new ForbiddenException("You don't have access to this survey");
    }

    private ObservationExportDto toObservationExportDto(Observation obs, Survey survey, boolean includeMedia) {
        ObservationExportDto.ObservationExportDtoBuilder builder = ObservationExportDto.builder()
                // Observation fields
                .observationId(obs.getId())
                .observationClientUuid(obs.getClientUuid())
                .speciesId(obs.getSpeciesId())
                .speciesCommonName(obs.getSpecies() != null ? obs.getSpecies().getCommonName() : null)
                .speciesScientificName(obs.getSpecies() != null ? obs.getSpecies().getScientificName() : null)
                .count(obs.getCount())
                .observationNotes(obs.getNotes())
                .observationCreatedAt(obs.getCreatedAt())
                .lifeStage(obs.getLifeStage())
                .sex(obs.getSex())
                .behavior(obs.getBehavior())
                .hostPlant(obs.getHostPlant())
                .microhabitat(obs.getMicrohabitat())
                .confidence(obs.getConfidence())
                .verificationStatus(obs.getVerificationStatus())
                .verifiedByUserId(obs.getVerifiedByUserId())
                .verifiedAt(obs.getVerifiedAt())
                .verificationNotes(obs.getVerificationNotes())
                // Survey fields
                .surveyId(survey.getId())
                .surveyClientUuid(survey.getClientUuid())
                .surveyStartedAt(survey.getStartedAt())
                .surveyEndedAt(survey.getEndedAt())
                .surveyLat(survey.getLat())
                .surveyLng(survey.getLng())
                .surveyLocationName(survey.getLocationName())
                .surveyNotes(survey.getNotes())
                .observersCount(survey.getObserversCount())
                .durationMinutes(survey.getDurationMinutes())
                .distanceMeters(survey.getDistanceMeters())
                .areaSqMeters(survey.getAreaSqMeters())
                .tempF(survey.getTempF())
                .windMph(survey.getWindMph())
                .cloudCoverPct(survey.getCloudCoverPct())
                .habitatType(survey.getHabitatType())
                // Project/Site/Group
                .projectId(survey.getProjectId())
                .projectName(survey.getProject() != null ? survey.getProject().getName() : null)
                .siteId(survey.getSiteId())
                .siteName(survey.getSite() != null ? survey.getSite().getName() : null)
                .groupId(survey.getProject() != null ? survey.getProject().getGroupId() : null)
                .groupName(survey.getProject() != null && survey.getProject().getGroup() != null 
                           ? survey.getProject().getGroup().getName() : null)
                // Observer
                .observerUserId(survey.getUserId())
                .observerEmail(survey.getUser() != null ? survey.getUser().getEmail() : null);

        // Include media URLs if requested - uses getStoragePath()
        if (includeMedia) {
            List<ObservationMedia> mediaList = mediaRepository.findByObservation_IdOrderByCreatedAtAsc(obs.getId());
            if (!mediaList.isEmpty()) {
                String urls = mediaList.stream()
                        .map(m -> baseUrl + "/api/media/files/" + m.getStoragePath())
                        .collect(Collectors.joining("; "));
                builder.mediaUrls(urls);
            }
        }

        return builder.build();
    }

    private void writeOutput(List<ObservationExportDto> data, String format, OutputStream out)
            throws IOException {
        switch (format.toLowerCase()) {
            case "json" -> objectMapper.writeValue(out, data);
            case "docx" -> writeDocx(data, out);
            case "pdf" -> writePdf(data, out);
            case "csv" -> writeCsv(data, out);
            default -> throw new IllegalArgumentException("Unsupported export format: " + format);
        }
        out.flush();
    }

    private void writeCsv(List<ObservationExportDto> data, OutputStream out) throws IOException {
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8));
        
        // Header
        writer.println(CSV_HEADER);
        
        // Data rows
        for (ObservationExportDto dto : data) {
            writer.println(toCsvRow(dto));
        }
        
        writer.flush();
    }


    private void writeDocx(List<ObservationExportDto> data, OutputStream out) throws IOException {
        try (XWPFDocument document = new XWPFDocument()) {
            XWPFParagraph title = document.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = title.createRun();
            titleRun.setBold(true);
            titleRun.setFontSize(16);
            titleRun.setText("Show Me Butterflies Observation Export");

            XWPFParagraph summary = document.createParagraph();
            XWPFRun summaryRun = summary.createRun();
            summaryRun.setText("Total observations: " + data.size());

            XWPFTable table = document.createTable(Math.max(data.size() + 1, 1), 8);

            String[] headers = {
                    "Species", "Scientific Name", "Count", "Life Stage",
                    "Sex", "Observed At", "Location", "Notes"
            };

            for (int i = 0; i < headers.length; i++) {
                table.getRow(0).getCell(i).setText(headers[i]);
            }

            for (int r = 0; r < data.size(); r++) {
                ObservationExportDto dto = data.get(r);
                XWPFTableRow row = table.getRow(r + 1);
                row.getCell(0).setText(safe(dto.getSpeciesCommonName()));
                row.getCell(1).setText(safe(dto.getSpeciesScientificName()));
                row.getCell(2).setText(safe(dto.getCount()));
                row.getCell(3).setText(safe(dto.getLifeStage()));
                row.getCell(4).setText(safe(dto.getSex()));
                row.getCell(5).setText(safe(dto.getObservationCreatedAt()));
                row.getCell(6).setText(safe(dto.getSurveyLocationName()));
                row.getCell(7).setText(safe(dto.getObservationNotes()));
            }

            document.write(out);
        }
    }

    private void writePdf(List<ObservationExportDto> data, OutputStream out) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

            PDPage page = new PDPage(PDRectangle.LETTER);
            document.addPage(page);

            PDPageContentStream content = new PDPageContentStream(document, page);
            float y = 750;
            float margin = 40;
            float lineHeight = 14;

            content.beginText();
            content.setFont(bold, 16);
            content.newLineAtOffset(margin, y);
            content.showText("Show Me Butterflies Observation Export");
            content.endText();

            y -= 24;
            content.beginText();
            content.setFont(regular, 10);
            content.newLineAtOffset(margin, y);
            content.showText("Total observations: " + data.size());
            content.endText();

            y -= 24;

            for (ObservationExportDto dto : data) {
                if (y < 80) {
                    content.close();
                    page = new PDPage(PDRectangle.LETTER);
                    document.addPage(page);
                    content = new PDPageContentStream(document, page);
                    y = 750;
                }

                List<String> lines = Arrays.asList(
                        "Species: " + safe(dto.getSpeciesCommonName()) + " (" + safe(dto.getSpeciesScientificName()) + ")",
                        "Count: " + safe(dto.getCount()) + " | Life Stage: " + safe(dto.getLifeStage()) + " | Sex: " + safe(dto.getSex()),
                        "Observed: " + safe(dto.getObservationCreatedAt()) + " | Location: " + safe(dto.getSurveyLocationName()),
                        "Notes: " + truncateForPdf(safe(dto.getObservationNotes()), 115)
                );

                for (String line : lines) {
                    content.beginText();
                    content.setFont(regular, 9);
                    content.newLineAtOffset(margin, y);
                    content.showText(sanitizePdfText(line));
                    content.endText();
                    y -= lineHeight;
                }

                y -= 8;
            }

            content.close();
            document.save(out);
        }
    }

    private String safe(Object value) {
        return value == null ? "" : value.toString();
    }

    private String truncateForPdf(String value, int maxLength) {
        if (value == null) return "";
        return value.length() <= maxLength ? value : value.substring(0, maxLength - 3) + "...";
    }

    private String sanitizePdfText(String value) {
        return value == null ? "" : value.replaceAll("[\\r\\n\\t]", " ").replaceAll("[^\\x20-\\x7E]", "?");
    }

    private static final String CSV_HEADER = String.join(",",
            "observation_id", "observation_client_uuid", "species_id", "species_common_name", 
            "species_scientific_name", "count", "observation_notes", "observation_created_at",
            "life_stage", "sex", "behavior", "host_plant", "microhabitat", "confidence",
            "verification_status", "verified_by_user_id", "verified_at", "verification_notes",
            "survey_id", "survey_client_uuid", "survey_started_at", "survey_ended_at",
            "survey_lat", "survey_lng", "survey_location_name", "survey_notes",
            "observers_count", "duration_minutes", "distance_meters", "area_sq_meters",
            "temp_f", "wind_mph", "cloud_cover_pct", "habitat_type",
            "project_id", "project_name", "site_id", "site_name", "group_id", "group_name",
            "observer_user_id", "observer_email", "media_urls"
    );

    private String toCsvRow(ObservationExportDto dto) {
        return String.join(",",
                csvEscape(dto.getObservationId()),
                csvEscape(dto.getObservationClientUuid()),
                csvEscape(dto.getSpeciesId()),
                csvEscape(dto.getSpeciesCommonName()),
                csvEscape(dto.getSpeciesScientificName()),
                csvEscape(dto.getCount()),
                csvEscape(dto.getObservationNotes()),
                csvEscape(dto.getObservationCreatedAt()),
                csvEscape(dto.getLifeStage()),
                csvEscape(dto.getSex()),
                csvEscape(dto.getBehavior()),
                csvEscape(dto.getHostPlant()),
                csvEscape(dto.getMicrohabitat()),
                csvEscape(dto.getConfidence()),
                csvEscape(dto.getVerificationStatus()),
                csvEscape(dto.getVerifiedByUserId()),
                csvEscape(dto.getVerifiedAt()),
                csvEscape(dto.getVerificationNotes()),
                csvEscape(dto.getSurveyId()),
                csvEscape(dto.getSurveyClientUuid()),
                csvEscape(dto.getSurveyStartedAt()),
                csvEscape(dto.getSurveyEndedAt()),
                csvEscape(dto.getSurveyLat()),
                csvEscape(dto.getSurveyLng()),
                csvEscape(dto.getSurveyLocationName()),
                csvEscape(dto.getSurveyNotes()),
                csvEscape(dto.getObserversCount()),
                csvEscape(dto.getDurationMinutes()),
                csvEscape(dto.getDistanceMeters()),
                csvEscape(dto.getAreaSqMeters()),
                csvEscape(dto.getTempF()),
                csvEscape(dto.getWindMph()),
                csvEscape(dto.getCloudCoverPct()),
                csvEscape(dto.getHabitatType()),
                csvEscape(dto.getProjectId()),
                csvEscape(dto.getProjectName()),
                csvEscape(dto.getSiteId()),
                csvEscape(dto.getSiteName()),
                csvEscape(dto.getGroupId()),
                csvEscape(dto.getGroupName()),
                csvEscape(dto.getObserverUserId()),
                csvEscape(dto.getObserverEmail()),
                csvEscape(dto.getMediaUrls())
        );
    }

    private String csvEscape(Object value) {
        if (value == null) {
            return "";
        }
        String str = value.toString();
        // If contains comma, newline, or quote, wrap in quotes and escape internal quotes
        if (str.contains(",") || str.contains("\n") || str.contains("\"")) {
            return "\"" + str.replace("\"", "\"\"") + "\"";
        }
        return str;
    }
}
