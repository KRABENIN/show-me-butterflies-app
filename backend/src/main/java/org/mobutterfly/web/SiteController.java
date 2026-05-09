package org.mobutterfly.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.mobutterfly.security.UserPrincipal;
import org.mobutterfly.service.SiteService;
import org.mobutterfly.web.dto.CreateSiteRequest;
import org.mobutterfly.web.dto.SiteDto;
import org.mobutterfly.web.dto.UpdateSiteRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SiteController {

    private final SiteService siteService;

    @GetMapping("/groups/{groupId}/sites")
    public ResponseEntity<List<SiteDto>> getGroupSites(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupId,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        List<SiteDto> sites = activeOnly
                ? siteService.getActiveGroupSites(principal.getUserId(), groupId)
                : siteService.getGroupSites(principal.getUserId(), groupId);
        return ResponseEntity.ok(sites);
    }

    @PostMapping("/groups/{groupId}/sites")
    public ResponseEntity<SiteDto> createSite(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupId,
            @Valid @RequestBody CreateSiteRequest request) {
        SiteDto site = siteService.createSite(principal.getUserId(), groupId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(site);
    }

    @GetMapping("/sites")
    public ResponseEntity<List<SiteDto>> getMySites(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<SiteDto> sites = siteService.getMySites(principal.getUserId());
        return ResponseEntity.ok(sites);
    }

    @GetMapping("/sites/{siteId}")
    public ResponseEntity<SiteDto> getSite(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID siteId) {
        SiteDto site = siteService.getSite(principal.getUserId(), siteId);
        return ResponseEntity.ok(site);
    }

    @PutMapping("/sites/{siteId}")
    public ResponseEntity<SiteDto> updateSite(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID siteId,
            @Valid @RequestBody UpdateSiteRequest request) {
        SiteDto site = siteService.updateSite(principal.getUserId(), siteId, request);
        return ResponseEntity.ok(site);
    }

    @DeleteMapping("/sites/{siteId}")
    public ResponseEntity<Void> deleteSite(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID siteId) {
        siteService.deleteSite(principal.getUserId(), siteId);
        return ResponseEntity.noContent().build();
    }
}
