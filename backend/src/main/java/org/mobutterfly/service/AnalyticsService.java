package org.mobutterfly.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mobutterfly.web.dto.analytics.AnalyticsBucketDto;
import org.mobutterfly.web.dto.analytics.AnalyticsSummaryDto;
import org.mobutterfly.web.dto.analytics.AnalyticsTimeseriesDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service for analytics and dashboard metrics.
 * Uses native SQL for efficient aggregation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final EntityManager entityManager;
    private final ProjectService projectService;

    // ========== User Analytics ==========

    @Transactional(readOnly = true)
    public AnalyticsSummaryDto getUserSummary(UUID userId, LocalDate startDate, LocalDate endDate, 
                                               boolean includeMediaCounts) {
        Instant start = toStartOfDay(startDate);
        Instant end = toEndOfDay(endDate);
        
        return buildSummary(
                "s.user_id = :userId",
                userId, null, start, end, includeMediaCounts);
    }

    @Transactional(readOnly = true)
    public AnalyticsTimeseriesDto getUserTimeseries(UUID userId, LocalDate startDate, LocalDate endDate, 
                                                     String bucket) {
        Instant start = toStartOfDay(startDate);
        Instant end = toEndOfDay(endDate);
        
        return buildTimeseries(
                "s.user_id = :userId",
                userId, null, start, end, bucket);
    }

    // ========== Project Analytics ==========

    @Transactional(readOnly = true)
    public AnalyticsSummaryDto getProjectSummary(UUID userId, UUID projectId, LocalDate startDate, 
                                                  LocalDate endDate, boolean includeMediaCounts) {
        // Verify access
        projectService.requireProjectAccess(projectId, userId);
        
        Instant start = toStartOfDay(startDate);
        Instant end = toEndOfDay(endDate);
        
        return buildSummary(
                "s.project_id = :projectId",
                null, projectId, start, end, includeMediaCounts);
    }

    @Transactional(readOnly = true)
    public AnalyticsTimeseriesDto getProjectTimeseries(UUID userId, UUID projectId, LocalDate startDate, 
                                                        LocalDate endDate, String bucket) {
        // Verify access
        projectService.requireProjectAccess(projectId, userId);
        
        Instant start = toStartOfDay(startDate);
        Instant end = toEndOfDay(endDate);
        
        return buildTimeseries(
                "s.project_id = :projectId",
                null, projectId, start, end, bucket);
    }

    // ========== Summary Builder ==========

    private AnalyticsSummaryDto buildSummary(String whereClause, UUID userId, UUID projectId,
                                              Instant start, Instant end, boolean includeMediaCounts) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ");
        sql.append("  COUNT(DISTINCT s.id) AS total_surveys, ");
        sql.append("  COUNT(o.id) AS total_observations, ");
        sql.append("  COALESCE(SUM(o.count), 0) AS total_individuals, ");
        sql.append("  COUNT(DISTINCT o.species_id) AS unique_species ");
        sql.append("FROM surveys s ");
        sql.append("LEFT JOIN observations o ON o.survey_id = s.id ");
        sql.append("WHERE ").append(whereClause);
        
        if (start != null) {
            sql.append(" AND s.started_at >= :startDate");
        }
        if (end != null) {
            sql.append(" AND s.started_at <= :endDate");
        }

        Query query = entityManager.createNativeQuery(sql.toString());
        setQueryParams(query, userId, projectId, start, end);

        Object[] row = (Object[]) query.getSingleResult();
        
        AnalyticsSummaryDto.AnalyticsSummaryDtoBuilder builder = AnalyticsSummaryDto.builder()
                .totalSurveys(toLong(row[0]))
                .totalObservations(toLong(row[1]))
                .totalIndividuals(toLong(row[2]))
                .uniqueSpeciesCount(toLong(row[3]));

        // Flagged observations count
        Long flaggedCount = countFlaggedObservations(whereClause, userId, projectId, start, end);
        builder.flaggedObservationsCount(flaggedCount);

        // Media counts if requested
        if (includeMediaCounts) {
            Long[] mediaCounts = countMedia(whereClause, userId, projectId, start, end);
            builder.observationsWithMediaCount(mediaCounts[0])
                   .mediaFilesCount(mediaCounts[1]);
        }

        // Add date range info
        builder.startDate(start != null ? start.toString() : null)
               .endDate(end != null ? end.toString() : null);

        return builder.build();
    }

    private Long countFlaggedObservations(String whereClause, UUID userId, UUID projectId,
                                           Instant start, Instant end) {
        try {
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT COUNT(DISTINCT o.id) ");
            sql.append("FROM surveys s ");
            sql.append("JOIN observations o ON o.survey_id = s.id ");
            sql.append("JOIN observation_flags f ON f.observation_id = o.id ");
            sql.append("WHERE ").append(whereClause);
            sql.append(" AND f.resolved_at IS NULL");
            
            if (start != null) {
                sql.append(" AND s.started_at >= :startDate");
            }
            if (end != null) {
                sql.append(" AND s.started_at <= :endDate");
            }

            Query query = entityManager.createNativeQuery(sql.toString());
            setQueryParams(query, userId, projectId, start, end);
            
            return toLong(query.getSingleResult());
        } catch (Exception e) {
            // Table might not exist or no flags
            log.debug("Could not count flagged observations: {}", e.getMessage());
            return 0L;
        }
    }

    private Long[] countMedia(String whereClause, UUID userId, UUID projectId,
                               Instant start, Instant end) {
        try {
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT ");
            sql.append("  COUNT(DISTINCT o.id) AS obs_with_media, ");
            sql.append("  COUNT(m.id) AS total_media ");
            sql.append("FROM surveys s ");
            sql.append("JOIN observations o ON o.survey_id = s.id ");
            sql.append("JOIN observation_media m ON m.observation_id = o.id ");
            sql.append("WHERE ").append(whereClause);
            
            if (start != null) {
                sql.append(" AND s.started_at >= :startDate");
            }
            if (end != null) {
                sql.append(" AND s.started_at <= :endDate");
            }

            Query query = entityManager.createNativeQuery(sql.toString());
            setQueryParams(query, userId, projectId, start, end);
            
            Object[] row = (Object[]) query.getSingleResult();
            return new Long[]{toLong(row[0]), toLong(row[1])};
        } catch (Exception e) {
            log.debug("Could not count media: {}", e.getMessage());
            return new Long[]{0L, 0L};
        }
    }

    // ========== Timeseries Builder ==========

    private AnalyticsTimeseriesDto buildTimeseries(String whereClause, UUID userId, UUID projectId,
                                                    Instant start, Instant end, String bucket) {
        String truncUnit = switch (bucket.toLowerCase()) {
            case "week" -> "week";
            case "month" -> "month";
            default -> "day";
        };

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ");
        sql.append("  date_trunc('").append(truncUnit).append("', s.started_at) AS bucket_start, ");
        sql.append("  COUNT(DISTINCT s.id) AS surveys_count, ");
        sql.append("  COUNT(o.id) AS observations_count, ");
        sql.append("  COALESCE(SUM(o.count), 0) AS individuals_count, ");
        sql.append("  COUNT(DISTINCT o.species_id) AS unique_species ");
        sql.append("FROM surveys s ");
        sql.append("LEFT JOIN observations o ON o.survey_id = s.id ");
        sql.append("WHERE ").append(whereClause);
        
        if (start != null) {
            sql.append(" AND s.started_at >= :startDate");
        }
        if (end != null) {
            sql.append(" AND s.started_at <= :endDate");
        }
        
        sql.append(" GROUP BY bucket_start ");
        sql.append(" ORDER BY bucket_start ASC");

        Query query = entityManager.createNativeQuery(sql.toString());
        setQueryParams(query, userId, projectId, start, end);

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();
        
        List<AnalyticsBucketDto> buckets = new ArrayList<>();
        for (Object[] row : rows) {
            buckets.add(AnalyticsBucketDto.builder()
                    .bucketStart(toInstantString(row[0]))
                    .surveysCount(toLong(row[1]))
                    .observationsCount(toLong(row[2]))
                    .individualsCount(toLong(row[3]))
                    .uniqueSpeciesCount(toLong(row[4]))
                    .build());
        }

        return AnalyticsTimeseriesDto.builder()
                .bucket(truncUnit)
                .startDate(start != null ? start.toString() : null)
                .endDate(end != null ? end.toString() : null)
                .buckets(buckets)
                .build();
    }

    // ========== Helpers ==========

    private void setQueryParams(Query query, UUID userId, UUID projectId, Instant start, Instant end) {
        if (userId != null) {
            query.setParameter("userId", userId);
        }
        if (projectId != null) {
            query.setParameter("projectId", projectId);
        }
        if (start != null) {
            query.setParameter("startDate", start);
        }
        if (end != null) {
            query.setParameter("endDate", end);
        }
    }

    private Instant toStartOfDay(LocalDate date) {
        return date != null ? date.atStartOfDay(ZoneOffset.UTC).toInstant() : null;
    }

    private Instant toEndOfDay(LocalDate date) {
        return date != null ? date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().minusMillis(1) : null;
    }

    private Long toLong(Object value) {
        if (value == null) return 0L;
        if (value instanceof Long) return (Long) value;
        if (value instanceof BigInteger) return ((BigInteger) value).longValue();
        if (value instanceof BigDecimal) return ((BigDecimal) value).longValue();
        if (value instanceof Number) return ((Number) value).longValue();
        return 0L;
    }

    private String toInstantString(Object value) {
        if (value == null) return null;
        if (value instanceof java.sql.Timestamp ts) {
            return ts.toInstant().toString();
        }
        if (value instanceof java.time.OffsetDateTime odt) {
            return odt.toInstant().toString();
        }
        if (value instanceof Instant inst) {
            return inst.toString();
        }
        return value.toString();
    }
}
