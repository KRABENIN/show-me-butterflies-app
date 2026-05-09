package org.mobutterfly.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

/**
 * Group membership entity linking users to groups with roles.
 * Roles: ADMIN, REVIEWER, MEMBER (stored as VARCHAR, validated by DB constraint)
 */
@Entity
@Table(name = "group_memberships",
       uniqueConstraints = @UniqueConstraint(columnNames = {"group_id", "user_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupMembership {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_REVIEWER = "REVIEWER";
    public static final String ROLE_MEMBER = "MEMBER";

    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Role within the group: ADMIN, REVIEWER, or MEMBER
     */
    @Column(name = "role", nullable = false, length = 20)
    @Builder.Default
    private String role = ROLE_MEMBER;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    @Column(name = "invited_by_user_id")
    private UUID invitedByUserId;

    @PrePersist
    protected void onCreate() {
        if (joinedAt == null) {
            joinedAt = Instant.now();
        }
    }

    /**
     * Check if this membership has admin privileges.
     */
    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    /**
     * Check if this membership can verify/flag observations.
     */
    public boolean canVerify() {
        return ROLE_ADMIN.equals(role) || ROLE_REVIEWER.equals(role);
    }

    /**
     * Check if this membership can create surveys/observations.
     */
    public boolean canCreate() {
        return true; // All roles can create
    }
}
