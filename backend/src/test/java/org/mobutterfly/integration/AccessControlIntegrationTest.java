package org.mobutterfly.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class AccessControlIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String user1Token;
    private String user2Token;
    private String user1SurveyId;

    @BeforeEach
    void setUp() throws Exception {
        String email1 = "access-test-user1-" + UUID.randomUUID() + "@test.com";
        String email2 = "access-test-user2-" + UUID.randomUUID() + "@test.com";
        String password = "testpass123";

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email1 + "\",\"password\":\"" + password + "\"}"));

        MvcResult login1 = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email1 + "\",\"password\":\"" + password + "\"}"))
                .andReturn();
        user1Token = objectMapper.readTree(login1.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email2 + "\",\"password\":\"" + password + "\"}"));

        MvcResult login2 = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email2 + "\",\"password\":\"" + password + "\"}"))
                .andReturn();
        user2Token = objectMapper.readTree(login2.getResponse().getContentAsString()).get("token").asText();

        String surveyClientUuid = UUID.randomUUID().toString();
        MvcResult surveyResult = mockMvc.perform(post("/api/surveys")
                .header("Authorization", "Bearer " + user1Token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"clientUuid\":\"" + surveyClientUuid + "\",\"startedAt\":\"" + Instant.now() + "\"}"))
                .andReturn();
        user1SurveyId = objectMapper.readTree(surveyResult.getResponse().getContentAsString()).get("id").asText();
    }

    @Test
    void exportSurvey_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/export/surveys/" + user1SurveyId))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void exportSurvey_owner_returns200() throws Exception {
        mockMvc.perform(get("/api/export/surveys/" + user1SurveyId)
                .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk());
    }

    @Test
    void exportSurvey_nonOwner_returns403() throws Exception {
        mockMvc.perform(get("/api/export/surveys/" + user1SurveyId)
                .header("Authorization", "Bearer " + user2Token))
                .andExpect(status().isForbidden());
    }

    @Test
    void analyticsMySummary_authenticated_returns200() throws Exception {
        mockMvc.perform(get("/api/analytics/my/summary")
                .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSurveys").isNumber());
    }

    @Test
    void analyticsMySummary_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/analytics/my/summary"))
                .andExpect(status().isUnauthorized());
    }
}
