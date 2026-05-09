package org.mobutterfly.web.dto;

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
public class ObservationFlagDto {

    private UUID id;
    private UUID observationId;
    private UUID flaggedByUserId;
    private String reason;
    private String note;
    private Instant createdAt;
    private Instant resolvedAt;
    private UUID resolvedByUserId;
    private String resolutionNote;
    private Boolean isResolved;
}
