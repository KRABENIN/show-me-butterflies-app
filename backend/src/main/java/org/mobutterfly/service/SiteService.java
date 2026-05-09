package org.mobutterfly.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mobutterfly.exception.NotFoundException;
import org.mobutterfly.model.Group;
import org.mobutterfly.model.Site;
import org.mobutterfly.repository.GroupRepository;
import org.mobutterfly.repository.SiteRepository;
import org.mobutterfly.web.dto.CreateSiteRequest;
import org.mobutterfly.web.dto.SiteDto;
import org.mobutterfly.web.dto.UpdateSiteRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SiteService {

    private final SiteRepository siteRepository;
    private final GroupRepository groupRepository;
    private final GroupService groupService;

    @Transactional
    public SiteDto createSite(UUID userId, UUID groupId, CreateSiteRequest request) {
        groupService.requireMembership(groupId, userId);

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new NotFoundException("Group not found"));

        if (siteRepository.existsByGroup_IdAndName(groupId, request.getName())) {
            throw new IllegalArgumentException("A site with this name already exists in the group");
        }

        Site site = Site.builder()
                .group(group)
                .name(request.getName())
                .description(request.getDescription())
                .lat(request.getLat())
                .lng(request.getLng())
                .county(request.getCounty())
                .habitatType(request.getHabitatType())
                .accessNotes(request.getAccessNotes())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .createdByUserId(userId)
                .build();

        site = siteRepository.save(site);
        log.info("Site {} created in group {} by user {}", site.getName(), groupId, userId);
        return toDto(site);
    }

    @Transactional(readOnly = true)
    public List<SiteDto> getGroupSites(UUID userId, UUID groupId) {
        groupService.requireMembership(groupId, userId);
        return siteRepository.findByGroup_IdOrderByNameAsc(groupId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SiteDto> getActiveGroupSites(UUID userId, UUID groupId) {
        groupService.requireMembership(groupId, userId);
        return siteRepository.findByGroup_IdAndIsActiveTrueOrderByNameAsc(groupId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SiteDto getSite(UUID userId, UUID siteId) {
        Site site = siteRepository.findByIdWithGroup(siteId)
                .orElseThrow(() -> new NotFoundException("Site not found"));
        groupService.requireMembership(site.getGroupId(), userId);
        return toDto(site);
    }

    @Transactional
    public SiteDto updateSite(UUID userId, UUID siteId, UpdateSiteRequest request) {
        Site site = siteRepository.findByIdWithGroup(siteId)
                .orElseThrow(() -> new NotFoundException("Site not found"));

        groupService.requireAdmin(site.getGroupId(), userId);

        if (request.getName() != null && !request.getName().equals(site.getName())) {
            if (siteRepository.existsByGroup_IdAndName(site.getGroupId(), request.getName())) {
                throw new IllegalArgumentException("A site with this name already exists in the group");
            }
            site.setName(request.getName());
        }

        if (request.getDescription() != null) site.setDescription(request.getDescription());
        if (request.getLat() != null) site.setLat(request.getLat());
        if (request.getLng() != null) site.setLng(request.getLng());
        if (request.getCounty() != null) site.setCounty(request.getCounty());
        if (request.getHabitatType() != null) site.setHabitatType(request.getHabitatType());
        if (request.getAccessNotes() != null) site.setAccessNotes(request.getAccessNotes());
        if (request.getIsActive() != null) site.setIsActive(request.getIsActive());

        site = siteRepository.save(site);
        log.info("Site {} updated by user {}", siteId, userId);
        return toDto(site);
    }

    @Transactional
    public void deleteSite(UUID userId, UUID siteId) {
        Site site = siteRepository.findByIdWithGroup(siteId)
                .orElseThrow(() -> new NotFoundException("Site not found"));
        groupService.requireAdmin(site.getGroupId(), userId);
        siteRepository.delete(site);
        log.info("Site {} deleted by user {}", siteId, userId);
    }

    @Transactional(readOnly = true)
    public List<SiteDto> getMySites(UUID userId) {
        return siteRepository.findActiveSitesForUser(userId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Site requireSiteAccess(UUID siteId, UUID userId) {
        Site site = siteRepository.findByIdWithGroup(siteId)
                .orElseThrow(() -> new NotFoundException("Site not found"));
        groupService.requireMembership(site.getGroupId(), userId);
        return site;
    }

    private SiteDto toDto(Site site) {
        return SiteDto.builder()
                .id(site.getId())
                .groupId(site.getGroupId())
                .groupName(site.getGroup() != null ? site.getGroup().getName() : null)
                .name(site.getName())
                .description(site.getDescription())
                .lat(site.getLat())
                .lng(site.getLng())
                .county(site.getCounty())
                .habitatType(site.getHabitatType())
                .accessNotes(site.getAccessNotes())
                .isActive(site.getIsActive())
                .createdAt(site.getCreatedAt())
                .createdByUserId(site.getCreatedByUserId())
                .build();
    }
}
