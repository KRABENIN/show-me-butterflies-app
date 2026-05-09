package org.mobutterfly.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mobutterfly.exception.NotFoundException;
import org.mobutterfly.model.Survey;
import org.mobutterfly.model.User;
import org.mobutterfly.repository.ProjectRepository;
import org.mobutterfly.repository.SiteRepository;
import org.mobutterfly.repository.SurveyRepository;
import org.mobutterfly.repository.UserRepository;
import org.mobutterfly.service.SurveyCreateResult;
import org.mobutterfly.web.dto.CreateSurveyRequest;
import org.mobutterfly.web.dto.SurveyDto;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SurveyService.
 * Tests upsert/dedupe behavior and ownership checks.
 */
@ExtendWith(MockitoExtension.class)
class SurveyServiceTest {

    @Mock
    private SurveyRepository surveyRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private SiteRepository siteRepository;

    @Mock
    private GroupService groupService;

    @InjectMocks
    private SurveyService surveyService;

    private UUID userId;
    private UUID surveyId;
    private User testUser;
    private Survey testSurvey;
    private CreateSurveyRequest createRequest;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        surveyId = UUID.randomUUID();

        testUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .passwordHash("hash")
                .build();

        testSurvey = Survey.builder()
                .id(surveyId)
                .clientUuid("client-uuid-123")
                .user(testUser)
                .startedAt(Instant.now())
                .build();

        createRequest = CreateSurveyRequest.builder()
                .clientUuid("client-uuid-123")
                .startedAt(Instant.now())
                .build();
    }

    @Test
    @DisplayName("createOrGet - creates new survey when clientUuid does not exist")
    void createOrGet_createsNewSurvey_whenClientUuidNotExists() {
        // Given
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(surveyRepository.findByClientUuidAndUser_Id("client-uuid-123", userId))
                .thenReturn(Optional.empty());
        when(surveyRepository.save(any(Survey.class))).thenReturn(testSurvey);

        // When
        SurveyCreateResult result = surveyService.createOrGet(userId, createRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.created()).isTrue();
        assertThat(result.survey().getClientUuid()).isEqualTo("client-uuid-123");
        verify(surveyRepository).save(any(Survey.class));
    }

    @Test
    @DisplayName("createOrGet - returns existing survey when clientUuid already exists (idempotent)")
    void createOrGet_returnsExisting_whenClientUuidExists() {
        // Given
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(surveyRepository.findByClientUuidAndUser_Id("client-uuid-123", userId))
                .thenReturn(Optional.of(testSurvey));

        // When
        SurveyCreateResult result = surveyService.createOrGet(userId, createRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.created()).isFalse();
        assertThat(result.survey().getId()).isEqualTo(surveyId);
        verify(surveyRepository, never()).save(any(Survey.class)); // Should NOT save
    }

    @Test
    @DisplayName("createOrGet - throws NotFoundException when user does not exist")
    void createOrGet_throwsNotFound_whenUserNotExists() {
        // Given
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> surveyService.createOrGet(userId, createRequest))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("User not found");


        verify(surveyRepository, never()).findByClientUuidAndUser_Id(any(), any());
        verify(surveyRepository, never()).save(any());
    }

    @Test
    @DisplayName("Dedupe constraint: same clientUuid for same user returns existing survey")
    void dedupeConstraint_sameClientUuidSameUser_returnsExisting() {
        // Given
        String clientUuid = "dedupe-test-uuid";
        CreateSurveyRequest request = CreateSurveyRequest.builder()
                .clientUuid(clientUuid)
                .startedAt(Instant.now())
                .build();

        Survey existingSurvey = Survey.builder()
                .id(UUID.randomUUID())
                .clientUuid(clientUuid)
                .user(testUser)
                .startedAt(Instant.now().minusSeconds(3600))
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(surveyRepository.findByClientUuidAndUser_Id(clientUuid, userId))
                .thenReturn(Optional.of(existingSurvey));

        // When
        SurveyCreateResult result = surveyService.createOrGet(userId, request);

        // Then
        assertThat(result.survey().getId()).isEqualTo(existingSurvey.getId());
        assertThat(result.created()).isFalse();
        verify(surveyRepository, never()).save(any());
    }
}
