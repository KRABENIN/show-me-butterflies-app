package org.mobutterfly.model;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * Survey participant entity - represents a group member who participated in a survey.
 * Uses composite primary key (survey_id, user_id).
 */
@Entity
@Table(name = "survey_participants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@IdClass(SurveyParticipant.SurveyParticipantId.class)
public class SurveyParticipant {

    @Id
    @Column(name = "survey_id", nullable = false)
    private UUID surveyId;

    @Id
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "survey_id", insertable = false, updatable = false)
    private Survey survey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @Column(name = "added_at", nullable = false, updatable = false)
    private Instant addedAt;

    @PrePersist
    protected void onCreate() {
        if (addedAt == null) {
            addedAt = Instant.now();
        }
    }

    /**
     * Composite primary key class for SurveyParticipant.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SurveyParticipantId implements Serializable {
        private UUID surveyId;
        private UUID userId;
    }
}
