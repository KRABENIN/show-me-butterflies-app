package org.mobutterfly.web;

import lombok.RequiredArgsConstructor;
import org.mobutterfly.security.UserPrincipal;
import org.mobutterfly.service.MediaService;
import org.mobutterfly.web.dto.MediaDto;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

/**
 * Controller for observation media (photo uploads).
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MediaController {

    private final MediaService mediaService;

    /**
     * Upload media for an observation.
     * POST /api/observations/{observationId}/media
     * 
     * @param file The image file
     * @param clientUuid Client-generated UUID for idempotency
     */
    @PostMapping(value = "/observations/{observationId}/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MediaDto> uploadMedia(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID observationId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("clientUuid") String clientUuid) {
        MediaDto media = mediaService.uploadMedia(
                principal.getUserId(), observationId, clientUuid, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(media);
    }

    /**
     * Get all media for an observation.
     * GET /api/observations/{observationId}/media
     */
    @GetMapping("/observations/{observationId}/media")
    public ResponseEntity<List<MediaDto>> getObservationMedia(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID observationId) {
        List<MediaDto> media = mediaService.getObservationMedia(
                principal.getUserId(), observationId);
        return ResponseEntity.ok(media);
    }

    /**
     * Get a single media item.
     * GET /api/media/{mediaId}
     */
    @GetMapping("/media/{mediaId}")
    public ResponseEntity<MediaDto> getMedia(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID mediaId) {
        MediaDto media = mediaService.getMedia(principal.getUserId(), mediaId);
        return ResponseEntity.ok(media);
    }

    /**
     * Delete media.
     * DELETE /api/media/{mediaId}
     */
    @DeleteMapping("/media/{mediaId}")
    public ResponseEntity<Void> deleteMedia(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID mediaId) {
        mediaService.deleteMedia(principal.getUserId(), mediaId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Serve media file.
     * GET /api/media/files/{year}/{month}/{day}/{filename}
     * 
     * This endpoint is public (images can be shared).
     */
    @GetMapping("/media/files/{year}/{month}/{day}/{filename:.+}")
    public ResponseEntity<Resource> serveFile(
            @PathVariable String year,
            @PathVariable String month,
            @PathVariable String day,
            @PathVariable String filename) {
        try {
            String storagePath = year + "/" + month + "/" + day + "/" + filename;
            Path filePath = mediaService.getFilePath(storagePath);

            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new UrlResource(filePath.toUri());

            // Determine content type
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CACHE_CONTROL, "max-age=31536000") // Cache for 1 year
                    .body(resource);

        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
