package org.mobutterfly.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Observation entity representing a butterfly sighting within a survey.
 * Includes enrichment fields for research data and verification status for QA/QC.
 */
@Entity
@Table(name = "observations",
       uniqueConstraints = @UniqueConstraint(columnNames = {"survey_id", "client_uuid"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Observation {

    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "client_uuid", nullable = false, length = 36)
    private String clientUuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "survey_id", nullable = false)
    private Survey survey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "species_id", nullable = false)
    private Species species;

    @Column(name = "count", nullable = false)
    private Integer count;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    /**
     * When the observation was made (set by observer, required).
     * Stored as observed_at in the DB.
     */
    @Column(name = "observed_at", nullable = false)
    private Instant observedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // ========== Chunk 4: Enrichment Fields ==========

    /**
     * Life stage of the observed butterfly.
     */
    @Column(name = "life_stage", length = 20)
    private String lifeStage;

    /**
     * Sex of the observed butterfly.
     */
    @Column(name = "sex", length = 20)
    private String sex;

    /**
     * Observed behavior(s) - can be comma-separated for multiple.
     */
    @Column(name = "behavior", length = 255)
    private String behavior;

    /**
     * Host plant if observed (especially relevant for larvae/eggs).
     */
    @Column(name = "host_plant", length = 255)
    private String hostPlant;

    /**
     * Microhabitat description.
     */
    @Column(name = "microhabitat", length = 255)
    private String microhabitat;

    /**
     * Observer's confidence in species identification.
     */
    @Column(name = "confidence", length = 20)
    private String confidence;

    // ========== Chunk 4: Verification Fields ==========

    /**
     * Verification status for QA/QC workflow.
     * Default: UNREVIEWED
     */
    @Column(name = "verification_status", nullable = false, length = 20)
    @Builder.Default
    private String verificationStatus = "UNREVIEWED";

    /**
     * User who verified this observation.
     */
    @Column(name = "verified_by_user_id")
    private UUID verifiedByUserId;

    /**
     * When the observation was verified.
     */
    @Column(name = "verified_at")
    private Instant verifiedAt;

    /**
     * Notes from the reviewer.
     */
    @Column(name = "verification_notes", columnDefinition = "TEXT")
    private String verificationNotes;

    // ========== Flags Relationship ==========

    @OneToMany(mappedBy = "observation", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ObservationFlag> flags = new ArrayList<>();

    // ========== Lifecycle ==========

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (observedAt == null) {
            observedAt = createdAt;
        }
        if (verificationStatus == null) {
            verificationStatus = "UNREVIEWED";
        }
    }

    // ========== Convenience Methods ==========

    public UUID getSurveyId() {
        return survey != null ? survey.getId() : null;
    }

    public UUID getSpeciesId() {
        return species != null ? species.getId() : null;
    }

    public boolean isVerified() {
        return "VERIFIED".equals(verificationStatus);
    }

    public boolean needsReview() {
        return "UNREVIEWED".equals(verificationStatus) || "NEEDS_INFO".equals(verificationStatus);
    }

    // ========== Life Stage Constants ==========
    public static final String LIFE_STAGE_EGG = "EGG";
    public static final String LIFE_STAGE_LARVA = "LARVA";
    public static final String LIFE_STAGE_PUPA = "PUPA";
    public static final String LIFE_STAGE_ADULT = "ADULT";
    public static final String LIFE_STAGE_UNKNOWN = "UNKNOWN";

    // ========== Sex Constants ==========
    public static final String SEX_MALE = "MALE";
    public static final String SEX_FEMALE = "FEMALE";
    public static final String SEX_UNKNOWN = "UNKNOWN";

    // ========== Confidence Constants ==========
    public static final String CONFIDENCE_LOW = "LOW";
    public static final String CONFIDENCE_MEDIUM = "MEDIUM";
    public static final String CONFIDENCE_HIGH = "HIGH";

    // ========== Verification Status Constants ==========
    public static final String STATUS_UNREVIEWED = "UNREVIEWED";
    public static final String STATUS_VERIFIED = "VERIFIED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_NEEDS_INFO = "NEEDS_INFO";
}
