package org.mobutterfly.repository;

import org.mobutterfly.model.Survey;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Survey entities.
 * 
 * NOTE: Survey has `User user` field (not `UUID userId`).
 * Spring Data derived queries use User_Id to traverse Survey.user.id
 */
@Repository
public interface SurveyRepository extends JpaRepository<Survey, UUID> {

    /**
     * Find a survey by clientUuid and user ID.
     * Used for idempotent upsert operations during offline sync.
     */
    Optional<Survey> findByClientUuidAndUser_Id(String clientUuid, UUID userId);

    /**
     * Find a survey by clientUuid alone.
     * Used for resolving client-generated UUIDs from route params.
     */
    Optional<Survey> findByClientUuid(String clientUuid);

    /**
     * Check if a survey exists for the given clientUuid and user.
     */
    boolean existsByClientUuidAndUser_Id(String clientUuid, UUID userId);

    /**
     * Find all surveys for a user, ordered by startedAt descending.
     */
    Page<Survey> findByUser_IdOrderByStartedAtDesc(UUID userId, Pageable pageable);

    /**
     * Find all surveys for a user (no pagination).
     */
    List<Survey> findByUser_IdOrderByStartedAtDesc(UUID userId);

    /**
     * Find survey with user eagerly loaded.
     */
    @Query("SELECT s FROM Survey s JOIN FETCH s.user WHERE s.id = :surveyId")
    Optional<Survey> findByIdWithUser(UUID surveyId);

    /**
     * Find surveys by project ID.
     */
    List<Survey> findByProject_IdOrderByStartedAtDesc(UUID projectId);

    /**
     * Count surveys for a user.
     */
    long countByUser_Id(UUID userId);

    /**
     * Count surveys for a project.
     */
    long countByProject_Id(UUID projectId);
}
