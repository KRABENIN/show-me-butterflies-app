package org.mobutterfly.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * DTO for Project entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDto {

    private UUID id;
    private UUID groupId;
    private String groupName;
    private String name;
    private String description;
    private String protocolNotes;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isActive;
    private Instant createdAt;
    private UUID createdByUserId;

    /**
     * Survey count (optional, populated when needed).
     */
    private Integer surveyCount;

    /**
     * Observation count (optional, populated when needed).
     */
    private Integer observationCount;
}
