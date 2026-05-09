package org.mobutterfly.repository;

import org.mobutterfly.model.Species;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface SpeciesRepository extends JpaRepository<Species, UUID> {

    @Override
    @EntityGraph(attributePaths = "family")
    Page<Species> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "family")
    Page<Species> findByFamily_Id(Long familyId, Pageable pageable);

    @EntityGraph(attributePaths = "family")
    Page<Species> findByFamily_FamilyNameIgnoreCase(String familyName, Pageable pageable);

    @EntityGraph(attributePaths = "family")
    Page<Species> findByCommonNameContainingIgnoreCaseOrScientificNameContainingIgnoreCase(
            String commonNamePart, String scientificNamePart, Pageable pageable);

    /**
     * Return all morph/variant rows that reference the given parent species.
     * Uses JOIN FETCH so the family association is loaded in the same query.
     */
    @Query("SELECT s FROM Species s JOIN FETCH s.family WHERE s.parentSpecies.id = :parentId AND s.isMorph = true ORDER BY s.morphType, s.commonName")
    List<Species> findMorphsByParentId(@Param("parentId") UUID parentId);
}