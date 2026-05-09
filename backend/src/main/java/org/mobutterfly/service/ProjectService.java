package org.mobutterfly.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mobutterfly.exception.NotFoundException;
import org.mobutterfly.model.Group;
import org.mobutterfly.model.GroupMembership;
import org.mobutterfly.model.Project;
import org.mobutterfly.repository.GroupRepository;
import org.mobutterfly.repository.ProjectRepository;
import org.mobutterfly.web.dto.CreateProjectRequest;
import org.mobutterfly.web.dto.ProjectDto;
import org.mobutterfly.web.dto.UpdateProjectRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing projects within groups.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final GroupRepository groupRepository;
    private final GroupService groupService;

    /**
     * Create a new project in a group (requires ADMIN role).
     */
    @Transactional
    public ProjectDto createProject(UUID userId, UUID groupId, CreateProjectRequest request) {
        // Verify user is admin of the group
        groupService.requireAdmin(groupId, userId);

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found"));

        // Check for duplicate name within group (uses Group_Id traversal)
        if (projectRepository.existsByGroup_IdAndName(groupId, request.getName())) {
            throw new IllegalArgumentException("A project with this name already exists in the group");
        }

        Project project = Project.builder()
                .group(group)
                .name(request.getName())
                .description(request.getDescription())
                .protocolNotes(request.getProtocolNotes())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .createdByUserId(userId)
                .build();

        project = projectRepository.save(project);

        log.info("Project {} created in group {} by user {}", project.getName(), groupId, userId);

        return toDto(project);
    }

    /**
     * Get all projects in a group (user must be a member).
     */
    @Transactional(readOnly = true)
    public List<ProjectDto> getGroupProjects(UUID userId, UUID groupId) {
        // Verify membership
        groupService.requireMembership(groupId, userId);

        // Uses Group_Id traversal
        List<Project> projects = projectRepository.findByGroup_IdOrderByCreatedAtDesc(groupId);

        return projects.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get active projects in a group (user must be a member).
     */
    @Transactional(readOnly = true)
    public List<ProjectDto> getActiveGroupProjects(UUID userId, UUID groupId) {
        // Verify membership
        groupService.requireMembership(groupId, userId);

        // Uses Group_Id traversal
        List<Project> projects = projectRepository.findByGroup_IdAndIsActiveTrueOrderByCreatedAtDesc(groupId);

        return projects.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get a single project (user must be a member of the project's group).
     */
    @Transactional(readOnly = true)
    public ProjectDto getProject(UUID userId, UUID projectId) {
        Project project = projectRepository.findByIdWithGroup(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found"));

        // Verify membership in the project's group
        groupService.requireMembership(project.getGroupId(), userId);

        return toDto(project);
    }

    /**
     * Update a project (requires ADMIN role in the group).
     */
    @Transactional
    public ProjectDto updateProject(UUID userId, UUID projectId, UpdateProjectRequest request) {
        Project project = projectRepository.findByIdWithGroup(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found"));

        // Verify user is admin of the group
        groupService.requireAdmin(project.getGroupId(), userId);

        // Check for duplicate name if changing (uses Group_Id traversal)
        if (request.getName() != null && !request.getName().equals(project.getName())) {
            if (projectRepository.existsByGroup_IdAndName(project.getGroupId(), request.getName())) {
                throw new IllegalArgumentException("A project with this name already exists in the group");
            }
            project.setName(request.getName());
        }

        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        if (request.getProtocolNotes() != null) {
            project.setProtocolNotes(request.getProtocolNotes());
        }
        if (request.getStartDate() != null) {
            project.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            project.setEndDate(request.getEndDate());
        }
        if (request.getIsActive() != null) {
            project.setIsActive(request.getIsActive());
        }

        project = projectRepository.save(project);

        log.info("Project {} updated by user {}", projectId, userId);

        return toDto(project);
    }

    /**
     * Delete a project (requires ADMIN role in the group).
     * Note: This will fail if surveys exist for this project (FK constraint).
     */
    @Transactional
    public void deleteProject(UUID userId, UUID projectId) {
        Project project = projectRepository.findByIdWithGroup(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found"));

        // Verify user is admin of the group
        groupService.requireAdmin(project.getGroupId(), userId);

        projectRepository.delete(project);

        log.info("Project {} deleted by user {}", projectId, userId);
    }

    /**
     * Get all active projects available to a user across all their groups.
     */
    @Transactional(readOnly = true)
    public List<ProjectDto> getMyProjects(UUID userId) {
        List<Project> projects = projectRepository.findActiveProjectsForUser(userId);

        return projects.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get the user's most recently created active project (for default selection).
     * Uses Pageable to limit to 1 result since JPQL doesn't support LIMIT.
     */
    @Transactional(readOnly = true)
    public ProjectDto getMostRecentProject(UUID userId) {
        List<Project> projects = projectRepository.findMostRecentActiveProjectForUser(
                userId, PageRequest.of(0, 1));
        
        if (projects.isEmpty()) {
            return null;
        }
        return toDto(projects.get(0));
    }

    /**
     * Verify user has access to a project (is a member of the project's group).
     */
    public GroupMembership requireProjectAccess(UUID projectId, UUID userId) {
        Project project = projectRepository.findByIdWithGroup(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found"));

        return groupService.requireMembership(project.getGroupId(), userId);
    }

    /**
     * Verify user has reviewer access to a project.
     */
    public GroupMembership requireProjectReviewerAccess(UUID projectId, UUID userId) {
        Project project = projectRepository.findByIdWithGroup(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found"));

        return groupService.requireReviewer(project.getGroupId(), userId);
    }

    // ========== Mapper ==========

    private ProjectDto toDto(Project project) {
        return ProjectDto.builder()
                .id(project.getId())
                .groupId(project.getGroupId())
                .groupName(project.getGroup() != null ? project.getGroup().getName() : null)
                .name(project.getName())
                .description(project.getDescription())
                .protocolNotes(project.getProtocolNotes())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .isActive(project.getIsActive())
                .createdAt(project.getCreatedAt())
                .createdByUserId(project.getCreatedByUserId())
                .build();
    }
}
