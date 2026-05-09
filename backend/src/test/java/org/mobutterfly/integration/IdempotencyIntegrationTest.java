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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class IdempotencyIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String authToken;
    private String surveyId;

    @BeforeEach
    void setUp() throws Exception {
        String email = "idempotency-test-" + UUID.randomUUID() + "@test.com";
        String password = "testpass123";

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk());

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();

        authToken = objectMapper.readTree(loginResult.getResponse().getContentAsString()).get("token").asText();

        String surveyClientUuid = UUID.randomUUID().toString();
        MvcResult surveyResult = mockMvc.perform(post("/api/surveys")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"clientUuid\":\"" + surveyClientUuid + "\",\"startedAt\":\"" + Instant.now() + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        surveyId = objectMapper.readTree(surveyResult.getResponse().getContentAsString()).get("id").asText();
    }

    @Test
    void surveyCreation_sameClientUuid_returnsExistingSurvey() throws Exception {
        String clientUuid = UUID.randomUUID().toString();
        Instant startedAt = Instant.now();

        MvcResult first = mockMvc.perform(post("/api/surveys")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"clientUuid\":\"" + clientUuid + "\",\"startedAt\":\"" + startedAt + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String firstId = objectMapper.readTree(first.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/surveys")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"clientUuid\":\"" + clientUuid + "\",\"startedAt\":\"" + startedAt + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(firstId)));
    }

    @Test
    void surveyCreation_differentClientUuid_createsSeparateSurveys() throws Exception {
        String clientUuid1 = UUID.randomUUID().toString();
        String clientUuid2 = UUID.randomUUID().toString();

        MvcResult first = mockMvc.perform(post("/api/surveys")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"clientUuid\":\"" + clientUuid1 + "\",\"startedAt\":\"" + Instant.now() + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        MvcResult second = mockMvc.perform(post("/api/surveys")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"clientUuid\":\"" + clientUuid2 + "\",\"startedAt\":\"" + Instant.now() + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String firstId = objectMapper.readTree(first.getResponse().getContentAsString()).get("id").asText();
        String secondId = objectMapper.readTree(second.getResponse().getContentAsString()).get("id").asText();

        org.junit.jupiter.api.Assertions.assertNotEquals(firstId, secondId);
    }
}
