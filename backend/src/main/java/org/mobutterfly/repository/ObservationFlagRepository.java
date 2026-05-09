package org.mobutterfly.repository;

import org.mobutterfly.model.ObservationFlag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ObservationFlagRepository extends JpaRepository<ObservationFlag, UUID> {

    List<ObservationFlag> findByObservation_IdOrderByCreatedAtDesc(UUID observationId);

    List<ObservationFlag> findByObservation_IdAndResolvedAtIsNullOrderByCreatedAtDesc(UUID observationId);

    long countByObservation_IdAndResolvedAtIsNull(UUID observationId);

    @Query("SELECT f FROM ObservationFlag f WHERE f.flaggedByUserId = :userId ORDER BY f.createdAt DESC")
    List<ObservationFlag> findByFlaggedByUserId(UUID userId);
}
