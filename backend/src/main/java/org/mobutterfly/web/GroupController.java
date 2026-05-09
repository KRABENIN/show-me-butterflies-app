package org.mobutterfly.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mobutterfly.security.UserPrincipal;
import org.mobutterfly.service.GroupService;
import org.mobutterfly.web.dto.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for group and membership management.
 */
@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    // ========== Group CRUD ==========

    /**
     * Create a new group. The creating user becomes ADMIN.
     * POST /api/groups
     */
    @PostMapping
    public ResponseEntity<GroupDto> createGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateGroupRequest request) {
        GroupDto group = groupService.createGroup(principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(group);
    }

    /**
     * Get all groups the authenticated user is a member of.
     * GET /api/groups
     */
    @GetMapping
    public ResponseEntity<List<GroupDto>> getMyGroups(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<GroupDto> groups = groupService.getMyGroups(principal.getUserId());
        return ResponseEntity.ok(groups);
    }

    /**
     * Get a single group by ID.
     * GET /api/groups/{groupId}
     */
    @GetMapping("/{groupId}")
    public ResponseEntity<GroupDto> getGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupId) {
        GroupDto group = groupService.getGroup(principal.getUserId(), groupId);
        return ResponseEntity.ok(group);
    }

    // ========== Membership Management ==========

    /**
     * Get all members of a group.
     * GET /api/groups/{groupId}/members
     */
    @GetMapping("/{groupId}/members")
    public ResponseEntity<List<GroupMembershipDto>> getGroupMembers(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupId) {
        List<GroupMembershipDto> members = groupService.getGroupMembers(principal.getUserId(), groupId);
        return ResponseEntity.ok(members);
    }

    /**
     * Add a member to a group (ADMIN only).
     * POST /api/groups/{groupId}/members
     */
    @PostMapping("/{groupId}/members")
    public ResponseEntity<GroupMembershipDto> addMember(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupId,
            @Valid @RequestBody AddMemberRequest request) {
        GroupMembershipDto membership = groupService.addMember(principal.getUserId(), groupId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(membership);
    }

    /**
     * Update a member's role (ADMIN only).
     * PUT /api/groups/{groupId}/members/{userId}
     */
    @PutMapping("/{groupId}/members/{userId}")
    public ResponseEntity<GroupMembershipDto> updateMemberRole(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupId,
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateMemberRoleRequest request) {
        GroupMembershipDto membership = groupService.updateMemberRole(
                principal.getUserId(), groupId, userId, request);
        return ResponseEntity.ok(membership);
    }

    /**
     * Remove a member from a group (ADMIN only).
     * DELETE /api/groups/{groupId}/members/{userId}
     */
    @DeleteMapping("/{groupId}/members/{userId}")
    public ResponseEntity<Void> removeMember(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupId,
            @PathVariable UUID userId) {
        groupService.removeMember(principal.getUserId(), groupId, userId);
        return ResponseEntity.noContent().build();
    }

    // ========== Self-Service Membership ==========

    /**
     * Join a group. First member becomes ADMIN, others become MEMBER.
     * POST /api/groups/{groupId}/join
     */
    @PostMapping("/{groupId}/join")
    public ResponseEntity<GroupMembershipDto> joinGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupId) {
        GroupMembershipDto membership = groupService.joinGroup(principal.getUserId(), groupId);
        return ResponseEntity.status(HttpStatus.CREATED).body(membership);
    }

    /**
     * Leave a group.
     * POST /api/groups/{groupId}/leave
     */
    @PostMapping("/{groupId}/leave")
    public ResponseEntity<Void> leaveGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupId) {
        groupService.leaveGroup(principal.getUserId(), groupId);
        return ResponseEntity.noContent().build();
    }
}
