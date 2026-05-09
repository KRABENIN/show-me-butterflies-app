package org.mobutterfly.repository;

import org.mobutterfly.model.GroupMembership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for GroupMembership entities.
 * 
 * NOTE: GroupMembership has `Group group` and `User user` fields (not UUID fields).
 * Spring Data derived queries must use Group_Id and User_Id to traverse relationships.
 */
@Repository
public interface GroupMembershipRepository extends JpaRepository<GroupMembership, UUID> {

    /**
     * Find a user's membership in a specific group.
     * Uses Group_Id and User_Id to traverse GroupMembership.group.id and GroupMembership.user.id
     */
    Optional<GroupMembership> findByGroup_IdAndUser_Id(UUID groupId, UUID userId);

    /**
     * Check if a user is a member of a group.
     */
    boolean existsByGroup_IdAndUser_Id(UUID groupId, UUID userId);

    /**
     * Find all memberships for a user.
     * Uses User_Id to traverse GroupMembership.user.id
     */
    List<GroupMembership> findByUser_Id(UUID userId);

    /**
     * Find all memberships for a group.
     * Uses Group_Id to traverse GroupMembership.group.id
     */
    List<GroupMembership> findByGroup_Id(UUID groupId);

    /**
     * Find all memberships for a group with a specific role.
     */
    List<GroupMembership> findByGroup_IdAndRole(UUID groupId, String role);

    /**
     * Count members in a group.
     */
    long countByGroup_Id(UUID groupId);

    /**
     * Count admins in a group.
     */
    @Query("SELECT COUNT(m) FROM GroupMembership m WHERE m.group.id = :groupId AND m.role = 'ADMIN'")
    long countAdminsByGroupId(UUID groupId);

    /**
     * Delete a membership by group and user.
     */
    void deleteByGroup_IdAndUser_Id(UUID groupId, UUID userId);

    /**
     * Find user's membership with group eagerly loaded.
     */
    @Query("SELECT m FROM GroupMembership m " +
           "JOIN FETCH m.group " +
           "WHERE m.user.id = :userId")
    List<GroupMembership> findByUserIdWithGroup(UUID userId);
}
