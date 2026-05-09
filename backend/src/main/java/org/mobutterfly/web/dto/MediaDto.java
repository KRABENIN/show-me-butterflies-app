package org.mobutterfly.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO for observation media (photos).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MediaDto {

    private UUID id;
    private String clientUuid;
    private UUID observationId;
    private String fileName;
    private String originalName;
    private String mimeType;
    private Long sizeBytes;
    private String url;
    private Instant createdAt;
    private UUID createdByUserId;
}
