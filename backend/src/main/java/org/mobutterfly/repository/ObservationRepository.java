package org.mobutterfly.repository;

import org.mobutterfly.model.Observation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ObservationRepository extends JpaRepository<Observation, UUID> {

    /**
     * Find observations by survey ID.
     */
    List<Observation> findBySurvey_IdOrderByCreatedAtAsc(UUID surveyId);

    /**
     * Check for existing observation with same clientUuid in survey.
     */
    Optional<Observation> findByClientUuidAndSurvey_Id(String clientUuid, UUID surveyId);

    /**
     * Find observation with survey eagerly loaded.
     */
    @Query("SELECT o FROM Observation o JOIN FETCH o.survey s JOIN FETCH o.species WHERE o.id = :id")
    Optional<Observation> findByIdWithSurveyAndSpecies(UUID id);

    /**
     * Count observations in a survey.
     */
    long countBySurvey_Id(UUID surveyId);

    // ========== User-level queries (for /observations/my) ==========

    /**
     * Paginated list of all observations for a user (newest first), with enriched joins.
     * A separate countQuery avoids the Hibernate in-memory pagination warning (HHH90003004).
     */
    @Query(value = "SELECT o FROM Observation o " +
                   "JOIN FETCH o.species sp " +
                   "JOIN FETCH sp.family " +
                   "JOIN FETCH o.survey sv " +
                   "LEFT JOIN FETCH sv.site " +
                   "LEFT JOIN FETCH sv.project " +
                   "WHERE sv.user.id = :userId " +
                   "ORDER BY o.createdAt DESC",
           countQuery = "SELECT COUNT(o) FROM Observation o WHERE o.survey.user.id = :userId")
    Page<Observation> findByUserId(@org.springframework.data.repository.query.Param("userId") UUID userId,
                                   Pageable pageable);

    /**
     * Paginated, filtered list of observations for a user.
     * Pass null for any parameter to skip that filter.
     * countQuery mirrors the WHERE clause without the JOIN FETCHes.
     */
    @Query(value = "SELECT o FROM Observation o " +
                   "JOIN FETCH o.species sp " +
                   "JOIN FETCH sp.family fam " +
                   "JOIN FETCH o.survey sv " +
                   "LEFT JOIN FETCH sv.site " +
                   "LEFT JOIN FETCH sv.project " +
                   "WHERE sv.user.id = :userId " +
                   "AND (:familyId IS NULL OR fam.id = :familyId) " +
                   "AND (:q IS NULL OR LOWER(sp.commonName) LIKE LOWER(CONCAT('%', :q, '%')) " +
                   "     OR LOWER(sp.scientificName) LIKE LOWER(CONCAT('%', :q, '%'))) " +
                   "AND (:startDate IS NULL OR o.observedAt >= :startDate) " +
                   "AND (:endDate IS NULL OR o.observedAt < :endDate) " +
                   "ORDER BY o.createdAt DESC",
           countQuery = "SELECT COUNT(o) FROM Observation o " +
                   "JOIN o.species sp JOIN sp.family fam " +
                   "WHERE o.survey.user.id = :userId " +
                   "AND (:familyId IS NULL OR fam.id = :familyId) " +
                   "AND (:q IS NULL OR LOWER(sp.commonName) LIKE LOWER(CONCAT('%', :q, '%')) " +
                   "     OR LOWER(sp.scientificName) LIKE LOWER(CONCAT('%', :q, '%'))) " +
                   "AND (:startDate IS NULL OR o.observedAt >= :startDate) " +
                   "AND (:endDate IS NULL OR o.observedAt < :endDate)")
    Page<Observation> findByUserIdFiltered(
            @org.springframework.data.repository.query.Param("userId") UUID userId,
            @org.springframework.data.repository.query.Param("familyId") Long familyId,
            @org.springframework.data.repository.query.Param("q") String q,
            @org.springframework.data.repository.query.Param("startDate") java.time.Instant startDate,
            @org.springframework.data.repository.query.Param("endDate") java.time.Instant endDate,
            Pageable pageable);

    /**
     * Total number of observations across all surveys for a user.
     */
    long countBySurvey_User_Id(UUID userId);

    /**
     * Count of distinct species observed by a user.
     */
    @Query("SELECT COUNT(DISTINCT o.species.id) FROM Observation o WHERE o.survey.user.id = :userId")
    long countUniqueSpeciesByUserId(@org.springframework.data.repository.query.Param("userId") UUID userId);

    // ========== Chunk 4: Review Queue Queries ==========

    /**
     * Find unreviewed observations for a project (review queue).
     */
    @Query("SELECT o FROM Observation o " +
           "JOIN o.survey s " +
           "JOIN s.project p " +
           "WHERE p.id = :projectId AND o.verificationStatus = 'UNREVIEWED' " +
           "ORDER BY o.createdAt ASC")
    Page<Observation> findUnreviewedByProjectId(UUID projectId, Pageable pageable);

    /**
     * Find observations needing info for a project.
     */
    @Query("SELECT o FROM Observation o " +
           "JOIN o.survey s " +
           "JOIN s.project p " +
           "WHERE p.id = :projectId AND o.verificationStatus = 'NEEDS_INFO' " +
           "ORDER BY o.createdAt ASC")
    Page<Observation> findNeedsInfoByProjectId(UUID projectId, Pageable pageable);

    /**
     * Find all observations needing review (UNREVIEWED or NEEDS_INFO) for a project.
     */
    @Query("SELECT o FROM Observation o " +
           "JOIN o.survey s " +
           "JOIN s.project p " +
           "WHERE p.id = :projectId AND o.verificationStatus IN ('UNREVIEWED', 'NEEDS_INFO') " +
           "ORDER BY o.createdAt ASC")
    Page<Observation> findReviewQueueByProjectId(UUID projectId, Pageable pageable);

    /**
     * Count unreviewed observations for a project.
     */
    @Query("SELECT COUNT(o) FROM Observation o " +
           "JOIN o.survey s " +
           "JOIN s.project p " +
           "WHERE p.id = :projectId AND o.verificationStatus = 'UNREVIEWED'")
    long countUnreviewedByProjectId(UUID projectId);

    /**
     * Count verified observations for a project.
     */
    @Query("SELECT COUNT(o) FROM Observation o " +
           "JOIN o.survey s " +
           "JOIN s.project p " +
           "WHERE p.id = :projectId AND o.verificationStatus = 'VERIFIED'")
    long countVerifiedByProjectId(UUID projectId);

    /**
     * Find observations by verification status for a project.
     */
    @Query("SELECT o FROM Observation o " +
           "JOIN o.survey s " +
           "JOIN s.project p " +
           "WHERE p.id = :projectId AND o.verificationStatus = :status " +
           "ORDER BY o.createdAt DESC")
    Page<Observation> findByProjectIdAndStatus(UUID projectId, String status, Pageable pageable);
}
