package org.mobutterfly.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO for GroupMembership entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroupMembershipDto {

    private UUID id;
    private UUID groupId;
    private String groupName;
    private UUID userId;
    private String userEmail;
    private String role;
    private Instant joinedAt;
    private UUID invitedByUserId;
}
