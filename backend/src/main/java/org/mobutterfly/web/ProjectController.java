package org.mobutterfly.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mobutterfly.security.UserPrincipal;
import org.mobutterfly.service.ProjectService;
import org.mobutterfly.web.dto.CreateProjectRequest;
import org.mobutterfly.web.dto.ProjectDto;
import org.mobutterfly.web.dto.UpdateProjectRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for project management within groups.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    // ========== Group-scoped Project Endpoints ==========

    /**
     * Get all projects in a group.
     * GET /api/groups/{groupId}/projects
     */
    @GetMapping("/groups/{groupId}/projects")
    public ResponseEntity<List<ProjectDto>> getGroupProjects(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupId,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {

        List<ProjectDto> projects = activeOnly
                ? projectService.getActiveGroupProjects(principal.getUserId(), groupId)
                : projectService.getGroupProjects(principal.getUserId(), groupId);

        return ResponseEntity.ok(projects);
    }

    /**
     * Create a new project in a group (ADMIN only).
     * POST /api/groups/{groupId}/projects
     */
    @PostMapping("/groups/{groupId}/projects")
    public ResponseEntity<ProjectDto> createProject(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupId,
            @Valid @RequestBody CreateProjectRequest request) {
        ProjectDto project = projectService.createProject(principal.getUserId(), groupId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(project);
    }

    // ========== Direct Project Endpoints ==========

    /**
     * Get all projects available to the authenticated user (across all groups).
     * GET /api/projects
     */
    @GetMapping("/projects")
    public ResponseEntity<List<ProjectDto>> getMyProjects(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<ProjectDto> projects = projectService.getMyProjects(principal.getUserId());
        return ResponseEntity.ok(projects);
    }

    /**
     * Get the user's most recently created active project (for default selection).
     * GET /api/projects/recent
     */
    @GetMapping("/projects/recent")
    public ResponseEntity<ProjectDto> getMostRecentProject(
            @AuthenticationPrincipal UserPrincipal principal) {
        ProjectDto project = projectService.getMostRecentProject(principal.getUserId());
        if (project == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(project);
    }

    /**
     * Get a single project by ID.
     * GET /api/projects/{projectId}
     */
    @GetMapping("/projects/{projectId}")
    public ResponseEntity<ProjectDto> getProject(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID projectId) {
        ProjectDto project = projectService.getProject(principal.getUserId(), projectId);
        return ResponseEntity.ok(project);
    }

    /**
     * Update a project (ADMIN only).
     * PUT /api/projects/{projectId}
     */
    @PutMapping("/projects/{projectId}")
    public ResponseEntity<ProjectDto> updateProject(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID projectId,
            @Valid @RequestBody UpdateProjectRequest request) {
        ProjectDto project = projectService.updateProject(principal.getUserId(), projectId, request);
        return ResponseEntity.ok(project);
    }

    /**
     * Delete a project (ADMIN only).
     * DELETE /api/projects/{projectId}
     */
    @DeleteMapping("/projects/{projectId}")
    public ResponseEntity<Void> deleteProject(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID projectId) {
        projectService.deleteProject(principal.getUserId(), projectId);
        return ResponseEntity.noContent().build();
    }
}
