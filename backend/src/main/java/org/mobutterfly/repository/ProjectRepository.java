package org.mobutterfly.repository;

import org.mobutterfly.model.Project;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Project entities.
 * 
 * NOTE: Project has `Group group` field (not `UUID groupId`).
 * Spring Data derived queries must use Group_Id to traverse the relationship.
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {

    /**
     * Find all projects in a group.
     * Uses Group_Id to traverse Project.group.id
     */
    List<Project> findByGroup_IdOrderByCreatedAtDesc(UUID groupId);

    /**
     * Find active projects in a group.
     */
    List<Project> findByGroup_IdAndIsActiveTrueOrderByCreatedAtDesc(UUID groupId);

    /**
     * Find a project by group and name.
     */
    Optional<Project> findByGroup_IdAndName(UUID groupId, String name);

    /**
     * Check if a project with the given name exists in a group.
     */
    boolean existsByGroup_IdAndName(UUID groupId, String name);

    /**
     * Find project with group eagerly loaded.
     */
    @Query("SELECT p FROM Project p JOIN FETCH p.group WHERE p.id = :projectId")
    Optional<Project> findByIdWithGroup(UUID projectId);

    /**
     * Find all active projects for groups that a user is a member of.
     * Useful for populating a user's project dropdown.
     */
    @Query("SELECT p FROM Project p " +
           "JOIN p.group g " +
           "JOIN g.memberships m " +
           "WHERE m.user.id = :userId AND p.isActive = true " +
           "ORDER BY p.createdAt DESC")
    List<Project> findActiveProjectsForUser(UUID userId);

    /**
     * Find the most recently created active project for a user.
     * Uses Pageable to get just the first result (JPQL doesn't support LIMIT).
     */
    @Query("SELECT p FROM Project p " +
           "JOIN p.group g " +
           "JOIN g.memberships m " +
           "WHERE m.user.id = :userId AND p.isActive = true " +
           "ORDER BY p.createdAt DESC")
    List<Project> findMostRecentActiveProjectForUser(UUID userId, Pageable pageable);
}
