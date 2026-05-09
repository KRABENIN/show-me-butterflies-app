package org.mobutterfly.repository;

import org.mobutterfly.model.Site;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SiteRepository extends JpaRepository<Site, UUID> {

    List<Site> findByGroup_IdOrderByNameAsc(UUID groupId);

    List<Site> findByGroup_IdAndIsActiveTrueOrderByNameAsc(UUID groupId);

    Optional<Site> findByGroup_IdAndName(UUID groupId, String name);

    boolean existsByGroup_IdAndName(UUID groupId, String name);

    @Query("SELECT s FROM Site s JOIN FETCH s.group WHERE s.id = :siteId")
    Optional<Site> findByIdWithGroup(UUID siteId);

    @Query("SELECT s FROM Site s " +
           "JOIN s.group g " +
           "JOIN g.memberships m " +
           "WHERE m.user.id = :userId AND s.isActive = true " +
           "ORDER BY g.name, s.name")
    List<Site> findActiveSitesForUser(UUID userId);

    long countByGroup_Id(UUID groupId);
}
