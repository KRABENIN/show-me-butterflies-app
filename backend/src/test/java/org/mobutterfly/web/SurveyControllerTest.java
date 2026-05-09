package org.mobutterfly.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mobutterfly.exception.ForbiddenException;
import org.mobutterfly.exception.NotFoundException;
import org.mobutterfly.security.JwtUtil;
import org.mobutterfly.security.UserPrincipal;
import org.mobutterfly.service.ObservationService;
import org.mobutterfly.service.SurveyCreateResult;
import org.mobutterfly.service.SurveyService;
import org.mobutterfly.web.dto.SurveyDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Controller tests for SurveyController.
 * Uses SecurityMockMvcRequestPostProcessors.authentication() which is compatible
 * with STATELESS Spring Security (session-based approaches are not).
 */
@WebMvcTest(SurveyController.class)
class SurveyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SurveyService surveyService;

    // ObservationService is not used by SurveyController but some auto-configurations
    // may try to wire it; keeping the mock prevents context failures.
    @MockBean
    private ObservationService observationService;

    @MockBean
    private JwtUtil jwtUtil;

    private UUID surveyId;
    private UUID userId;
    private SurveyDto testSurveyDto;

    @BeforeEach
    void setUp() {
        surveyId = UUID.randomUUID();
        userId = UUID.randomUUID();

        testSurveyDto = SurveyDto.builder()
                .id(surveyId)
                .clientUuid("test-client-uuid")
                .userId(userId)
                .startedAt(Instant.now())
                .open(true)
                .build();
    }

    // ---------------------------------------------------------------------------
    // GET /api/surveys/{id}
    // ---------------------------------------------------------------------------

    @Test
    @DisplayName("GET /api/surveys/{id} - returns 200 when user owns survey")
    void getSurvey_returns200_whenUserOwnsSurvey() throws Exception {
        when(surveyService.getSurvey(any(), any())).thenReturn(testSurveyDto);

        mockMvc.perform(get("/api/surveys/{id}", surveyId)
                        .with(authentication(buildAuth(userId)))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(surveyId.toString()))
                .andExpect(jsonPath("$.clientUuid").value("test-client-uuid"));
    }

    @Test
    @DisplayName("GET /api/surveys/{id} - returns 403 when user does not own survey")
    void getSurvey_returns403_whenUserDoesNotOwnSurvey() throws Exception {
        when(surveyService.getSurvey(any(), any()))
                .thenThrow(new ForbiddenException("You don't have access to this survey"));

        mockMvc.perform(get("/api/surveys/{id}", surveyId)
                        .with(authentication(buildAuth(UUID.fromString("00000000-0000-0000-0000-000000000001"))))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/surveys/{id} - returns 404 when survey does not exist")
    void getSurvey_returns404_whenSurveyNotExists() throws Exception {
        when(surveyService.getSurvey(any(), any()))
                .thenThrow(new NotFoundException("Survey not found"));

        mockMvc.perform(get("/api/surveys/{id}", UUID.randomUUID())
                        .with(authentication(buildAuth(userId)))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/surveys - returns 201 Created for a new survey")
    void createSurvey_returns201_forNewSurvey() throws Exception {
        when(surveyService.createOrGet(any(), any()))
                .thenReturn(new SurveyCreateResult(testSurveyDto, true));

        String body = """
                {"clientUuid":"test-client-uuid","startedAt":"2025-01-01T00:00:00Z"}
                """;

        mockMvc.perform(post("/api/surveys")
                        .with(authentication(buildAuth(userId)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clientUuid").value("test-client-uuid"));
    }

    @Test
    @DisplayName("POST /api/surveys - returns 200 OK for duplicate clientUuid (idempotent)")
    void createSurvey_returns200_forDuplicateClientUuid() throws Exception {
        when(surveyService.createOrGet(any(), any()))
                .thenReturn(new SurveyCreateResult(testSurveyDto, false));

        String body = """
                {"clientUuid":"test-client-uuid","startedAt":"2025-01-01T00:00:00Z"}
                """;

        mockMvc.perform(post("/api/surveys")
                        .with(authentication(buildAuth(userId)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(surveyId.toString()));
    }

    // ---------------------------------------------------------------------------
    // Helper
    // ---------------------------------------------------------------------------

    /**
     * Build a fully-authenticated {@link Authentication} backed by a {@link UserPrincipal}
     * mock. Using {@code SecurityMockMvcRequestPostProcessors.authentication()} is the
     * correct way to inject auth in MockMvc when the app uses STATELESS sessions.
     */
    private Authentication buildAuth(UUID userId) {
        UserPrincipal principal = Mockito.mock(UserPrincipal.class);
        Mockito.when(principal.getUserId()).thenReturn(userId);
        return new UsernamePasswordAuthenticationToken(
                principal,
                "N/A",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }
}
