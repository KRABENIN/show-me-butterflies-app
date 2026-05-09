package org.mobutterfly.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

/**
 * Flag entity for QA/QC workflow on observations.
 * Allows reviewers to flag issues with observations.
 */
@Entity
@Table(name = "observation_flags")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObservationFlag {

    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "observation_id", nullable = false)
    private Observation observation;

    @Column(name = "flagged_by_user_id", nullable = false)
    private UUID flaggedByUserId;

    @Column(name = "reason", nullable = false, length = 50)
    private String reason;

    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Column(name = "resolved_by_user_id")
    private UUID resolvedByUserId;

    @Column(name = "resolution_note", columnDefinition = "TEXT")
    private String resolutionNote;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public boolean isResolved() {
        return resolvedAt != null;
    }

    public UUID getObservationId() {
        return observation != null ? observation.getId() : null;
    }

    // ========== Reason Constants ==========
    public static final String REASON_WRONG_SPECIES = "WRONG_SPECIES";
    public static final String REASON_WRONG_COUNT = "WRONG_COUNT";
    public static final String REASON_DUPLICATE = "DUPLICATE";
    public static final String REASON_LOCATION_ERROR = "LOCATION_ERROR";
    public static final String REASON_DATE_ERROR = "DATE_ERROR";
    public static final String REASON_PHOTO_REQUIRED = "PHOTO_REQUIRED";
    public static final String REASON_NEEDS_REVIEW = "NEEDS_REVIEW";
    public static final String REASON_OTHER = "OTHER";
}
