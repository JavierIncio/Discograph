package com.discograph.label.controller;

import com.discograph.TestcontainersConfiguration;
import com.discograph.label.model.Label;
import com.discograph.label.repository.LabelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class LabelControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LabelRepository labelRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM release");
        jdbcTemplate.update("DELETE FROM label");
    }

    @Test
    void createLabelReturns201AndLocation() throws Exception {
        String location = mockMvc.perform(post("/api/labels")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "name": "Harvest Records",
                                  "countryCode": "gb",
                                  "website": "https://example.com",
                                  "description": "British record label."
                                }
                                """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/labels/")))
            .andExpect(jsonPath("$.name").value("Harvest Records"))
            .andExpect(jsonPath("$.countryCode").value("GB"))
            .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Harvest Records"));
    }

    @Test
    void listLabelsSupportsSearchAndSort() throws Exception {
        labelRepository.save(new Label("Harvest"));
        labelRepository.save(new Label("Blue Note"));
        labelRepository.save(new Label("ECM"));

        mockMvc.perform(get("/api/labels")
                .param("search", "ar")
                .param("sort", "name,asc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.content[0].name").value("Harvest"));
    }

    @Test
    void updateLabelReplacesResource() throws Exception {
        Label saved = labelRepository.save(new Label("Harvest"));

        mockMvc.perform(put("/api/labels/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "name": "Harvest Records",
                                  "countryCode": "GB",
                                  "website": "https://example.com",
                                  "description": "Updated"
                                }
                                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Harvest Records"))
            .andExpect(jsonPath("$.description").value("Updated"));
    }

    @Test
    void deleteLabelReturns204() throws Exception {
        Label saved = labelRepository.save(new Label("Harvest"));

        mockMvc.perform(delete("/api/labels/{id}", saved.getId()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/labels/{id}", saved.getId()))
            .andExpect(status().isNotFound());
    }

    @Test
    void createLabelRejectsInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/labels")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                { "name": "", "countryCode": "GBR" }
                                """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[?(@.field=='name')]").exists())
            .andExpect(jsonPath("$.errors[?(@.field=='countryCode')]").exists());
    }
}
