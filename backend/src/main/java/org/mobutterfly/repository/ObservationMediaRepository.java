package org.mobutterfly.repository;

import org.mobutterfly.model.ObservationMedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ObservationMediaRepository extends JpaRepository<ObservationMedia, UUID> {

    /**
     * Find all media for an observation.
     */
    List<ObservationMedia> findByObservation_IdOrderByCreatedAtAsc(UUID observationId);

    /**
     * Find media by clientUuid and observation (for idempotency).
     */
    Optional<ObservationMedia> findByClientUuidAndObservation_Id(String clientUuid, UUID observationId);

    /**
     * Check if media exists for clientUuid and observation.
     */
    boolean existsByClientUuidAndObservation_Id(String clientUuid, UUID observationId);

    /**
     * Count media for an observation.
     */
    long countByObservation_Id(UUID observationId);

    /**
     * Find media with observation loaded.
     */
    @Query("SELECT m FROM ObservationMedia m JOIN FETCH m.observation WHERE m.id = :mediaId")
    Optional<ObservationMedia> findByIdWithObservation(UUID mediaId);
}
