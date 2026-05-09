package org.mobutterfly.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mobutterfly.exception.ForbiddenException;
import org.mobutterfly.exception.NotFoundException;
import org.mobutterfly.model.Group;
import org.mobutterfly.model.GroupMembership;
import org.mobutterfly.model.User;
import org.mobutterfly.repository.GroupMembershipRepository;
import org.mobutterfly.repository.GroupRepository;
import org.mobutterfly.repository.UserRepository;
import org.mobutterfly.web.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing groups and memberships.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMembershipRepository membershipRepository;
    private final UserRepository userRepository;

    /**
     * Create a new group. The creating user becomes ADMIN.
     */
    @Transactional
    public GroupDto createGroup(UUID userId, CreateGroupRequest request) {
        // Check for duplicate name
        if (groupRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("A group with this name already exists");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        // Create the group
        Group group = Group.builder()
                .name(request.getName())
                .description(request.getDescription())
                .createdByUserId(userId)
                .build();
        group = groupRepository.save(group);

        // Make creator an ADMIN
        GroupMembership membership = GroupMembership.builder()
                .group(group)
                .user(user)
                .role(GroupMembership.ROLE_ADMIN)
                .build();
        membershipRepository.save(membership);

        log.info("Group created: {} by user {}", group.getName(), userId);

        return toDto(group, GroupMembership.ROLE_ADMIN);
    }

    /**
     * Get all groups the user is a member of.
     */
    @Transactional(readOnly = true)
    public List<GroupDto> getMyGroups(UUID userId) {
        List<GroupMembership> memberships = membershipRepository.findByUserIdWithGroup(userId);

        return memberships.stream()
                .map(m -> toDto(m.getGroup(), m.getRole()))
                .collect(Collectors.toList());
    }

    /**
     * Get a single group by ID (user must be a member).
     */
    @Transactional(readOnly = true)
    public GroupDto getGroup(UUID userId, UUID groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found"));

        // Uses Group_Id and User_Id traversal
        GroupMembership membership = membershipRepository.findByGroup_IdAndUser_Id(groupId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this group"));

        return toDto(group, membership.getRole());
    }

    /**
     * Get all members of a group (user must be a member).
     */
    @Transactional(readOnly = true)
    public List<GroupMembershipDto> getGroupMembers(UUID userId, UUID groupId) {
        // Verify user is a member
        requireMembership(groupId, userId);

        // Uses Group_Id traversal
        List<GroupMembership> memberships = membershipRepository.findByGroup_Id(groupId);

        return memberships.stream()
                .map(this::toMembershipDto)
                .collect(Collectors.toList());
    }

    /**
     * Add a member to a group (requires ADMIN role).
     */
    @Transactional
    public GroupMembershipDto addMember(UUID adminUserId, UUID groupId, AddMemberRequest request) {
        // Verify admin
        requireAdmin(groupId, adminUserId);

        // Find the user to add
        User userToAdd = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new NotFoundException("User not found with email: " + request.getEmail()));

        // Check if already a member (uses Group_Id and User_Id traversal)
        if (membershipRepository.existsByGroup_IdAndUser_Id(groupId, userToAdd.getId())) {
            throw new IllegalArgumentException("User is already a member of this group");
        }

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found"));

        // Create membership
        GroupMembership membership = GroupMembership.builder()
                .group(group)
                .user(userToAdd)
                .role(request.getRole() != null ? request.getRole() : GroupMembership.ROLE_MEMBER)
                .invitedByUserId(adminUserId)
                .build();
        membership = membershipRepository.save(membership);

        log.info("Member {} added to group {} with role {} by {}", 
                 userToAdd.getEmail(), group.getName(), membership.getRole(), adminUserId);

        return toMembershipDto(membership);
    }

    /**
     * Update a member's role (requires ADMIN role).
     */
    @Transactional
    public GroupMembershipDto updateMemberRole(UUID adminUserId, UUID groupId, UUID memberUserId, 
                                                UpdateMemberRoleRequest request) {
        // Verify admin
        requireAdmin(groupId, adminUserId);

        // Uses Group_Id and User_Id traversal
        GroupMembership membership = membershipRepository.findByGroup_IdAndUser_Id(groupId, memberUserId)
                .orElseThrow(() -> new NotFoundException("Member not found in group"));

        // Prevent removing the last admin
        if (membership.getRole().equals(GroupMembership.ROLE_ADMIN) && 
            !request.getRole().equals(GroupMembership.ROLE_ADMIN)) {
            long adminCount = membershipRepository.countAdminsByGroupId(groupId);
            if (adminCount <= 1) {
                throw new IllegalArgumentException("Cannot remove the last admin from the group");
            }
        }

        membership.setRole(request.getRole());
        membership = membershipRepository.save(membership);

        log.info("Member {} role updated to {} in group {} by {}", 
                 memberUserId, request.getRole(), groupId, adminUserId);

        return toMembershipDto(membership);
    }

    /**
     * Remove a member from a group (requires ADMIN role).
     */
    @Transactional
    public void removeMember(UUID adminUserId, UUID groupId, UUID memberUserId) {
        // Verify admin
        requireAdmin(groupId, adminUserId);

        // Uses Group_Id and User_Id traversal
        GroupMembership membership = membershipRepository.findByGroup_IdAndUser_Id(groupId, memberUserId)
                .orElseThrow(() -> new NotFoundException("Member not found in group"));

        // Prevent removing the last admin
        if (membership.getRole().equals(GroupMembership.ROLE_ADMIN)) {
            long adminCount = membershipRepository.countAdminsByGroupId(groupId);
            if (adminCount <= 1) {
                throw new IllegalArgumentException("Cannot remove the last admin from the group");
            }
        }

        membershipRepository.delete(membership);

        log.info("Member {} removed from group {} by {}", memberUserId, groupId, adminUserId);
    }

    /**
     * Join a group (if no members, user becomes ADMIN; otherwise they join as MEMBER).
     * This is the "first member becomes admin" flow mentioned in seed migration.
     */
    @Transactional
    public GroupMembershipDto joinGroup(UUID userId, UUID groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found"));

        // Check if already a member (uses Group_Id and User_Id traversal)
        if (membershipRepository.existsByGroup_IdAndUser_Id(groupId, userId)) {
            throw new IllegalArgumentException("You are already a member of this group");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        // First member becomes admin (uses Group_Id traversal)
        long memberCount = membershipRepository.countByGroup_Id(groupId);
        String role = memberCount == 0 ? GroupMembership.ROLE_ADMIN : GroupMembership.ROLE_MEMBER;

        GroupMembership membership = GroupMembership.builder()
                .group(group)
                .user(user)
                .role(role)
                .build();
        membership = membershipRepository.save(membership);

        log.info("User {} joined group {} with role {}", userId, group.getName(), role);

        return toMembershipDto(membership);
    }

    /**
     * Leave a group.
     */
    @Transactional
    public void leaveGroup(UUID userId, UUID groupId) {
        // Uses Group_Id and User_Id traversal
        GroupMembership membership = membershipRepository.findByGroup_IdAndUser_Id(groupId, userId)
                .orElseThrow(() -> new NotFoundException("You are not a member of this group"));

        // Prevent last admin from leaving
        if (membership.getRole().equals(GroupMembership.ROLE_ADMIN)) {
            long adminCount = membershipRepository.countAdminsByGroupId(groupId);
            if (adminCount <= 1) {
                throw new IllegalArgumentException("Cannot leave group as the last admin. Promote another admin first.");
            }
        }

        membershipRepository.delete(membership);

        log.info("User {} left group {}", userId, groupId);
    }

    // ========== Role Checking Utilities ==========

    /**
     * Get user's membership in a group (or null if not a member).
     */
    public Optional<GroupMembership> getMembership(UUID groupId, UUID userId) {
        // Uses Group_Id and User_Id traversal
        return membershipRepository.findByGroup_IdAndUser_Id(groupId, userId);
    }

    /**
     * Require user to be a member of the group.
     */
    public GroupMembership requireMembership(UUID groupId, UUID userId) {
        // Uses Group_Id and User_Id traversal
        return membershipRepository.findByGroup_IdAndUser_Id(groupId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this group"));
    }

    /**
     * Require user to be an admin of the group.
     */
    public GroupMembership requireAdmin(UUID groupId, UUID userId) {
        GroupMembership membership = requireMembership(groupId, userId);
        if (!membership.isAdmin()) {
            throw new ForbiddenException("Admin role required for this action");
        }
        return membership;
    }

    /**
     * Require user to be a reviewer or admin of the group.
     */
    public GroupMembership requireReviewer(UUID groupId, UUID userId) {
        GroupMembership membership = requireMembership(groupId, userId);
        if (!membership.canVerify()) {
            throw new ForbiddenException("Reviewer or Admin role required for this action");
        }
        return membership;
    }

    // ========== Mappers ==========

    private GroupDto toDto(Group group, String currentUserRole) {
        return GroupDto.builder()
                .id(group.getId())
                .name(group.getName())
                .description(group.getDescription())
                .createdAt(group.getCreatedAt())
                .createdByUserId(group.getCreatedByUserId())
                .memberCount(group.getMemberships() != null ? group.getMemberships().size() : null)
                .projectCount(group.getProjects() != null ? group.getProjects().size() : null)
                .currentUserRole(currentUserRole)
                .build();
    }

    private GroupMembershipDto toMembershipDto(GroupMembership membership) {
        return GroupMembershipDto.builder()
                .id(membership.getId())
                .groupId(membership.getGroup().getId())
                .groupName(membership.getGroup().getName())
                .userId(membership.getUser().getId())
                .userEmail(membership.getUser().getEmail())
                .role(membership.getRole())
                .joinedAt(membership.getJoinedAt())
                .invitedByUserId(membership.getInvitedByUserId())
                .build();
    }
}
