package org.mobutterfly.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO for Group entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupDto {

    private UUID id;
    private String name;
    private String description;
    private Instant createdAt;
    private UUID createdByUserId;

    /**
     * Number of members in the group (optional, populated when needed).
     */
    private Integer memberCount;

    /**
     * Number of projects in the group (optional, populated when needed).
     */
    private Integer projectCount;

    /**
     * Current user's role in this group (optional, populated when needed).
     */
    private String currentUserRole;
}
