package org.mobutterfly.integration;

import com.fasterxml.jackson.databind.JsonNode;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class ExportCorrectnessIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String authToken;

    private static final String[] EXPECTED_HEADERS = {
            "observation_id", "observation_client_uuid", "species_id", "species_common_name",
            "species_scientific_name", "count", "observation_notes", "observation_created_at"
    };

    @BeforeEach
    void setUp() throws Exception {
        String email = "export-test-" + UUID.randomUUID() + "@test.com";
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"testpass123\"}"));

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"testpass123\"}"))
                .andReturn();
        authToken = objectMapper.readTree(login.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void exportCsv_hasCorrectHeaderStart() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/export/my-surveys?format=csv")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andReturn();

        String csv = result.getResponse().getContentAsString();
        String headerLine = csv.split("\n")[0].trim();

        for (String expectedHeader : EXPECTED_HEADERS) {
            assertTrue(headerLine.contains(expectedHeader),
                    "CSV should contain header: " + expectedHeader);
        }
    }

    @Test
    void exportJson_isValidArray() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/export/my-surveys?format=json")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertTrue(json.isArray(), "JSON export should be an array");
    }

    @Test
    void exportCsv_hasContentDisposition() throws Exception {
        mockMvc.perform(get("/api/export/my-surveys?format=csv")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition",
                        org.hamcrest.Matchers.containsString("attachment")));
    }
}
