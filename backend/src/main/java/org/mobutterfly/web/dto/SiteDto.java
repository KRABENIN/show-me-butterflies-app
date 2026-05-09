package org.mobutterfly.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SiteDto {
    private UUID id;
    private UUID groupId;
    private String groupName;
    private String name;
    private String description;
    private BigDecimal lat;
    private BigDecimal lng;
    private String county;
    private String habitatType;
    private String accessNotes;
    private Boolean isActive;
    private Instant createdAt;
    private UUID createdByUserId;
    private Integer surveyCount;
}
