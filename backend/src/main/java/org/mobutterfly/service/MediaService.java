package org.mobutterfly.service;

import lombok.extern.slf4j.Slf4j;
import org.mobutterfly.exception.ForbiddenException;
import org.mobutterfly.exception.NotFoundException;
import org.mobutterfly.model.Observation;
import org.mobutterfly.model.ObservationMedia;
import org.mobutterfly.repository.ObservationMediaRepository;
import org.mobutterfly.repository.ObservationRepository;
import org.mobutterfly.web.dto.MediaDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing observation media (photo uploads).
 */
@Service
@Slf4j
public class MediaService {

    private final ObservationMediaRepository mediaRepository;
    private final ObservationRepository observationRepository;
    private final GroupService groupService;
    private final Path uploadPath;
    private final String baseUrl;

    // Allowed MIME types for photos
    private static final List<String> ALLOWED_MIME_TYPES = List.of(
            "image/jpeg",
            "image/png",
            "image/gif",
            "image/webp",
            "image/heic",
            "image/heif"
    );

    // Max file size: 10MB
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    public MediaService(
            ObservationMediaRepository mediaRepository,
            ObservationRepository observationRepository,
            GroupService groupService,
            @Value("${app.upload.path:uploads}") String uploadPathStr,
            @Value("${app.upload.base-url:/api/media/files}") String baseUrl) {
        this.mediaRepository = mediaRepository;
        this.observationRepository = observationRepository;
        this.groupService = groupService;
        this.uploadPath = Paths.get(uploadPathStr).toAbsolutePath().normalize();
        this.baseUrl = baseUrl;

        // Create upload directory if it doesn't exist
        try {
            Files.createDirectories(this.uploadPath);
            log.info("Upload directory: {}", this.uploadPath);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    /**
     * Upload media for an observation (idempotent by clientUuid).
     */
    @Transactional
    public MediaDto uploadMedia(UUID userId, UUID observationId, String clientUuid, MultipartFile file) {
        // Validate file
        validateFile(file);

        // Get observation and check access
        Observation observation = observationRepository.findByIdWithSurveyAndSpecies(observationId)
                .orElseThrow(() -> new NotFoundException("Observation not found"));

        checkUploadPermission(observation, userId);

        // Check for existing media with same clientUuid (idempotency)
        Optional<ObservationMedia> existing = mediaRepository.findByClientUuidAndObservation_Id(
                clientUuid, observationId);
        if (existing.isPresent()) {
            log.debug("Media already exists with clientUuid: {}", clientUuid);
            return toDto(existing.get());
        }

        // Generate unique filename with date-based directory
        String originalName = file.getOriginalFilename();
        String extension = getFileExtension(originalName);
        String fileName = UUID.randomUUID().toString() + extension;
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String storagePath = datePath + "/" + fileName;

        // Create directory and save file
        try {
            Path targetDir = uploadPath.resolve(datePath);
            Files.createDirectories(targetDir);
            Path targetPath = targetDir.resolve(fileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.info("Saved file: {}", targetPath);
        } catch (IOException e) {
            log.error("Failed to save file", e);
            throw new RuntimeException("Failed to save file", e);
        }

        // Create media record
        ObservationMedia media = ObservationMedia.builder()
                .clientUuid(clientUuid)
                .observation(observation)
                .fileName(fileName)
                .originalName(originalName)
                .mimeType(file.getContentType())
                .sizeBytes(file.getSize())
                .storagePath(storagePath)
                .createdByUserId(userId)
                .build();

        media = mediaRepository.save(media);
        log.info("Media {} created for observation {} by user {}", media.getId(), observationId, userId);

        return toDto(media);
    }

    /**
     * Get all media for an observation.
     */
    @Transactional(readOnly = true)
    public List<MediaDto> getObservationMedia(UUID userId, UUID observationId) {
        Observation observation = observationRepository.findById(observationId)
                .orElseThrow(() -> new NotFoundException("Observation not found"));

        checkViewPermission(observation, userId);

        return mediaRepository.findByObservation_IdOrderByCreatedAtAsc(observationId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get a single media item.
     */
    @Transactional(readOnly = true)
    public MediaDto getMedia(UUID userId, UUID mediaId) {
        ObservationMedia media = mediaRepository.findByIdWithObservation(mediaId)
                .orElseThrow(() -> new NotFoundException("Media not found"));

        checkViewPermission(media.getObservation(), userId);

        return toDto(media);
    }

    /**
     * Delete media (owner or admin only).
     */
    @Transactional
    public void deleteMedia(UUID userId, UUID mediaId) {
        ObservationMedia media = mediaRepository.findByIdWithObservation(mediaId)
                .orElseThrow(() -> new NotFoundException("Media not found"));

        checkDeletePermission(media, userId);

        // Delete file from disk
        try {
            Path filePath = uploadPath.resolve(media.getStoragePath());
            Files.deleteIfExists(filePath);
            log.info("Deleted file: {}", filePath);
        } catch (IOException e) {
            log.warn("Failed to delete file: {}", media.getStoragePath(), e);
        }

        mediaRepository.delete(media);
        log.info("Media {} deleted by user {}", mediaId, userId);
    }

    /**
     * Get file path for serving (used by controller).
     */
    public Path getFilePath(String storagePath) {
        return uploadPath.resolve(storagePath).normalize();
    }

    // ========== Validation ==========

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum allowed (10MB)");
        }

        String mimeType = file.getContentType();
        if (mimeType == null || !ALLOWED_MIME_TYPES.contains(mimeType.toLowerCase())) {
            throw new IllegalArgumentException("File type not allowed. Allowed: JPEG, PNG, GIF, WebP, HEIC");
        }
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return ".jpg"; // Default
        }
        return fileName.substring(fileName.lastIndexOf(".")).toLowerCase();
    }

    // ========== Permission Checks ==========

    private void checkUploadPermission(Observation observation, UUID userId) {
        // Owner can always upload
        if (observation.getSurvey().getUserId().equals(userId)) {
            return;
        }

        // If part of a project, group members can upload
        if (observation.getSurvey().getProject() != null) {
            try {
                groupService.requireMembership(
                        observation.getSurvey().getProject().getGroupId(), userId);
                return;
            } catch (ForbiddenException e) {
                // Fall through
            }
        }

        throw new ForbiddenException("You don't have permission to upload media to this observation");
    }

    private void checkViewPermission(Observation observation, UUID userId) {
        // Owner can always view
        if (observation.getSurvey().getUserId().equals(userId)) {
            return;
        }

        // If part of a project, group members can view
        if (observation.getSurvey().getProject() != null) {
            try {
                groupService.requireMembership(
                        observation.getSurvey().getProject().getGroupId(), userId);
                return;
            } catch (ForbiddenException e) {
                // Fall through
            }
        }

        throw new ForbiddenException("You don't have access to this observation's media");
    }

    private void checkDeletePermission(ObservationMedia media, UUID userId) {
        // Creator can delete
        if (userId.equals(media.getCreatedByUserId())) {
            return;
        }

        // Survey owner can delete
        if (media.getObservation().getSurvey().getUserId().equals(userId)) {
            return;
        }

        // If part of a project, admin can delete
        if (media.getObservation().getSurvey().getProject() != null) {
            try {
                groupService.requireAdmin(
                        media.getObservation().getSurvey().getProject().getGroupId(), userId);
                return;
            } catch (ForbiddenException e) {
                // Fall through
            }
        }

        throw new ForbiddenException("You don't have permission to delete this media");
    }

    // ========== Mapper ==========

    private MediaDto toDto(ObservationMedia media) {
        return MediaDto.builder()
                .id(media.getId())
                .clientUuid(media.getClientUuid())
                .observationId(media.getObservationId())
                .fileName(media.getFileName())
                .originalName(media.getOriginalName())
                .mimeType(media.getMimeType())
                .sizeBytes(media.getSizeBytes())
                .url(baseUrl + "/" + media.getStoragePath())
                .createdAt(media.getCreatedAt())
                .createdByUserId(media.getCreatedByUserId())
                .build();
    }
}
