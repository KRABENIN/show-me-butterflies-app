package org.mobutterfly.repository;

import org.mobutterfly.model.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Group entities.
 */
@Repository
public interface GroupRepository extends JpaRepository<Group, UUID> {

    /**
     * Find a group by name.
     */
    Optional<Group> findByName(String name);

    /**
     * Check if a group with the given name exists.
     */
    boolean existsByName(String name);

    /**
     * Find all groups that a user is a member of.
     */
    @Query("SELECT DISTINCT g FROM Group g " +
           "JOIN g.memberships m " +
           "WHERE m.user.id = :userId " +
           "ORDER BY g.name")
    List<Group> findByMemberUserId(UUID userId);

    /**
     * Find all groups (for admin listing).
     */
    List<Group> findAllByOrderByNameAsc();
}
