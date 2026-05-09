package org.mobutterfly.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Survey entity representing a field survey session.
 * Supports both personal surveys (project_id = null) and research project surveys.
 */
@Entity
@Table(name = "surveys",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "client_uuid"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Survey {

    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "client_uuid", nullable = false, length = 36)
    private String clientUuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @Column(name = "lat", precision = 10, scale = 8)
    private BigDecimal lat;

    @Column(name = "lng", precision = 11, scale = 8)
    private BigDecimal lng;

    @Column(name = "location_name")
    private String locationName;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "participants_free_text", columnDefinition = "TEXT")
    private String participantsFreeText;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // ========== Chunk 2: Site relationship ==========

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "site_id")
    private Site site;

    // ========== Chunk 3: Project + Protocol Fields ==========

    /**
     * Research project this survey belongs to.
     * NULL for personal/legacy surveys; required for research mode.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;

    /**
     * Number of observers participating in this survey.
     */
    @Column(name = "observers_count")
    private Integer observersCount;

    /**
     * Total survey duration in minutes.
     */
    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    /**
     * Distance traveled during transect survey (meters).
     */
    @Column(name = "distance_meters")
    private Integer distanceMeters;

    /**
     * Area covered during area search survey (square meters).
     */
    @Column(name = "area_sq_meters")
    private Integer areaSqMeters;

    /**
     * Temperature at survey time (Fahrenheit).
     */
    @Column(name = "temp_f", precision = 5, scale = 2)
    private BigDecimal tempF;

    /**
     * Wind speed at survey time (miles per hour).
     */
    @Column(name = "wind_mph", precision = 5, scale = 2)
    private BigDecimal windMph;

    /**
     * Cloud cover percentage (0-100).
     */
    @Column(name = "cloud_cover_pct")
    private Integer cloudCoverPct;

    /**
     * Primary habitat type at survey location.
     */
    @Column(name = "habitat_type", length = 100)
    private String habitatType;

    // ========== Relationships ==========

    /**
     * Lazy-loaded observations. BatchSize(20) avoids N+1 when listing surveys by
     * loading up to 20 survey collections in a single secondary SELECT.
     */
    @OneToMany(mappedBy = "survey", cascade = CascadeType.ALL, orphanRemoval = true)
    @org.hibernate.annotations.BatchSize(size = 20)
    @Builder.Default
    private List<Observation> observations = new ArrayList<>();

    // ========== Lifecycle ==========

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    // ========== Convenience Methods ==========

    public UUID getUserId() {
        return user != null ? user.getId() : null;
    }

    public UUID getSiteId() {
        return site != null ? site.getId() : null;
    }

    public UUID getProjectId() {
        return project != null ? project.getId() : null;
    }

    /**
     * Check if this is a research project survey (vs personal survey).
     */
    public boolean isResearchSurvey() {
        return project != null;
    }

    /**
     * Check if the survey is still open (not ended).
     */
    public boolean isOpen() {
        return endedAt == null;
    }
}
