package org.mobutterfly.repository;

import org.mobutterfly.model.SurveyParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for SurveyParticipant entity.
 */
@Repository
public interface SurveyParticipantRepository extends JpaRepository<SurveyParticipant, SurveyParticipant.SurveyParticipantId> {

    /**
     * Find all participants for a survey.
     */
    List<SurveyParticipant> findBySurveyId(UUID surveyId);

    /**
     * Find all surveys a user participated in.
     */
    List<SurveyParticipant> findByUserId(UUID userId);

    /**
     * Delete all participants for a survey.
     */
    @Modifying
    @Query("DELETE FROM SurveyParticipant sp WHERE sp.surveyId = :surveyId")
    void deleteBySurveyId(@Param("surveyId") UUID surveyId);

    /**
     * Check if a user is a participant in a survey.
     */
    boolean existsBySurveyIdAndUserId(UUID surveyId, UUID userId);
}
