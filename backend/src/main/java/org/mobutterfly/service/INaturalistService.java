package org.mobutterfly.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mobutterfly.web.dto.SpeciesPhotoDto;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for fetching species photos from iNaturalist API.
 * Uses in-memory caching to avoid repeated API calls.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class INaturalistService {

    private static final String INAT_API_BASE = "https://api.inaturalist.org/v1";
    private static final int MAX_PHOTOS = 10;
    
    // Thread-safe in-memory cache: this bean is a singleton so multiple request threads
    // can reach it concurrently. ConcurrentHashMap avoids data races on put/get.
    private final Map<String, CacheEntry> photoCache = new ConcurrentHashMap<>();
    private static final long CACHE_TTL_MS = 24 * 60 * 60 * 1000L; // 24 hours

    /**
     * Get photos for a species by scientific name.
     * Returns up to MAX_PHOTOS unique photos from iNaturalist observations.
     */
    public List<SpeciesPhotoDto> getPhotosForSpecies(String scientificName) {
        if (scientificName == null || scientificName.isBlank()) {
            return Collections.emptyList();
        }

        // Check cache first
        String cacheKey = scientificName.toLowerCase().trim();
        CacheEntry cached = photoCache.get(cacheKey);
        if (cached != null && !cached.isExpired()) {
            log.debug("Returning cached photos for: {}", scientificName);
            return cached.photos;
        }

        try {
            List<SpeciesPhotoDto> photos = fetchFromINaturalist(scientificName);
            
            // Cache the results
            photoCache.put(cacheKey, new CacheEntry(photos, System.currentTimeMillis()));
            
            return photos;
        } catch (Exception e) {
            log.error("Failed to fetch iNaturalist photos for: {}", scientificName, e);
            
            // Return cached data even if expired, as fallback
            if (cached != null) {
                return cached.photos;
            }
            return Collections.emptyList();
        }
    }

    private List<SpeciesPhotoDto> fetchFromINaturalist(String scientificName) {
        RestTemplate restTemplate = new RestTemplate();
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "MO-Butterfly-Survey/1.0 (contact@mobutterfly.org)");
        
        // First, search for the taxon to get its ID
        String taxonSearchUrl = UriComponentsBuilder
                .fromHttpUrl(INAT_API_BASE + "/taxa")
                .queryParam("q", scientificName)
                .queryParam("rank", "species")
                .queryParam("is_active", "true")
                .queryParam("per_page", "1")
                .build()
                .toUriString();

        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        try {
            ResponseEntity<Map> taxonResponse = restTemplate.exchange(
                    taxonSearchUrl, HttpMethod.GET, entity, Map.class);
            
            if (taxonResponse.getBody() == null) {
                return Collections.emptyList();
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> results = (List<Map<String, Object>>) 
                    taxonResponse.getBody().get("results");
            
            if (results == null || results.isEmpty()) {
                log.debug("No iNaturalist taxon found for: {}", scientificName);
                return Collections.emptyList();
            }

            // Get the taxon ID
            Integer taxonId = (Integer) results.get(0).get("id");
            if (taxonId == null) {
                return Collections.emptyList();
            }

            // Now fetch observations with photos for this taxon
            String observationsUrl = UriComponentsBuilder
                    .fromHttpUrl(INAT_API_BASE + "/observations")
                    .queryParam("taxon_id", taxonId)
                    .queryParam("photos", "true")
                    .queryParam("quality_grade", "research")
                    .queryParam("order_by", "votes")
                    .queryParam("per_page", String.valueOf(MAX_PHOTOS * 2)) // Fetch extra in case some lack photos
                    .build()
                    .toUriString();

            ResponseEntity<Map> obsResponse = restTemplate.exchange(
                    observationsUrl, HttpMethod.GET, entity, Map.class);

            if (obsResponse.getBody() == null) {
                return Collections.emptyList();
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> observations = (List<Map<String, Object>>) 
                    obsResponse.getBody().get("results");

            if (observations == null || observations.isEmpty()) {
                // Fallback: try taxon photos directly
                return getTaxonDefaultPhotos(results.get(0));
            }

            List<SpeciesPhotoDto> photos = new ArrayList<>();
            Set<String> seenUrls = new HashSet<>();

            for (Map<String, Object> obs : observations) {
                if (photos.size() >= MAX_PHOTOS) break;

                @SuppressWarnings("unchecked")
                List<Map<String, Object>> obsPhotos = (List<Map<String, Object>>) obs.get("photos");
                if (obsPhotos == null || obsPhotos.isEmpty()) continue;

                for (Map<String, Object> photo : obsPhotos) {
                    if (photos.size() >= MAX_PHOTOS) break;

                    String url = (String) photo.get("url");
                    if (url == null || seenUrls.contains(url)) continue;

                    // Convert to medium size
                    url = url.replace("/square.", "/medium.");
                    seenUrls.add(url);

                    String attribution = (String) photo.get("attribution");
                    String license = getLicenseAbbr(photo.get("license_code"));

                    photos.add(SpeciesPhotoDto.builder()
                            .url(url)
                            .attribution(attribution)
                            .license(license)
                            .source("iNaturalist")
                            .build());
                }
            }

            log.info("Fetched {} photos from iNaturalist for: {}", photos.size(), scientificName);
            return photos;

        } catch (Exception e) {
            log.error("iNaturalist API error for {}: {}", scientificName, e.getMessage());
            throw e;
        }
    }

    private List<SpeciesPhotoDto> getTaxonDefaultPhotos(Map<String, Object> taxon) {
        @SuppressWarnings("unchecked")
        Map<String, Object> defaultPhoto = (Map<String, Object>) taxon.get("default_photo");
        if (defaultPhoto == null) {
            return Collections.emptyList();
        }

        String url = (String) defaultPhoto.get("medium_url");
        if (url == null) {
            url = (String) defaultPhoto.get("url");
            if (url != null) {
                url = url.replace("/square.", "/medium.");
            }
        }

        if (url == null) {
            return Collections.emptyList();
        }

        return List.of(SpeciesPhotoDto.builder()
                .url(url)
                .attribution((String) defaultPhoto.get("attribution"))
                .license(getLicenseAbbr(defaultPhoto.get("license_code")))
                .source("iNaturalist")
                .build());
    }

    private String getLicenseAbbr(Object licenseCode) {
        if (licenseCode == null) return null;
        String code = licenseCode.toString().toUpperCase();
        return switch (code) {
            case "CC0" -> "CC0";
            case "CC-BY" -> "CC BY";
            case "CC-BY-NC" -> "CC BY-NC";
            case "CC-BY-SA" -> "CC BY-SA";
            case "CC-BY-NC-SA" -> "CC BY-NC-SA";
            case "CC-BY-ND" -> "CC BY-ND";
            case "CC-BY-NC-ND" -> "CC BY-NC-ND";
            default -> code;
        };
    }

    /**
     * Simple cache entry with TTL.
     */
    private static class CacheEntry {
        final List<SpeciesPhotoDto> photos;
        final long timestamp;

        CacheEntry(List<SpeciesPhotoDto> photos, long timestamp) {
            this.photos = photos;
            this.timestamp = timestamp;
        }

        boolean isExpired() {
            return System.currentTimeMillis() - timestamp > CACHE_TTL_MS;
        }
    }

    /**
     * Clear the photo cache. Useful for testing or manual refresh.
     */
    public void clearCache() {
        photoCache.clear();
        log.info("iNaturalist photo cache cleared");
    }
}
