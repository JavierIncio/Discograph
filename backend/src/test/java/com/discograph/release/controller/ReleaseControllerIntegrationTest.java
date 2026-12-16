package com.discograph.release.controller;

import com.discograph.TestcontainersConfiguration;
import com.discograph.album.model.Album;
import com.discograph.album.repository.AlbumRepository;
import com.discograph.label.model.Label;
import com.discograph.label.repository.LabelRepository;
import com.discograph.release.model.Release;
import com.discograph.release.model.ReleaseFormat;
import com.discograph.release.repository.ReleaseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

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
class ReleaseControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private LabelRepository labelRepository;

    @Autowired
    private ReleaseRepository releaseRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM release");
        jdbcTemplate.update("DELETE FROM album");
        jdbcTemplate.update("DELETE FROM label");
    }

    @Test
    void createReleaseReturns201AndLocation() throws Exception {
        Album album = albumRepository.save(new Album("The Dark Side of the Moon"));
        Label label = labelRepository.save(new Label("Harvest"));

        String location = mockMvc.perform(post("/api/albums/{albumId}/releases", album.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "releaseDate": "1973-03-01",
                                  "countryCode": "gb",
                                  "format": "VINYL",
                                  "editionDescription": "UK first press",
                                  "catalogNumber": "SHVL 804",
                                  "barcode": "5099902987613",
                                  "labelId": %d,
                                  "mediaCount": 1,
                                  "notes": "Gatefold sleeve",
                                  "externalReleaseId": "mb-123"
                                }
                                """.formatted(label.getId())))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/releases/")))
            .andExpect(jsonPath("$.albumId").value(album.getId()))
            .andExpect(jsonPath("$.labelId").value(label.getId()))
            .andExpect(jsonPath("$.labelName").value("Harvest"))
            .andExpect(jsonPath("$.countryCode").value("GB"))
            .andExpect(jsonPath("$.format").value("VINYL"))
            .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.catalogNumber").value("SHVL 804"));
    }

    @Test
    void listReleasesByAlbumReturnsOrderedList() throws Exception {
        Album album = albumRepository.save(new Album("Wish You Were Here"));
        Release later = new Release(album);
        later.setReleaseDate(LocalDate.of(2011, 9, 23));
        later.setFormat(ReleaseFormat.CD);
        releaseRepository.save(later);
        Release earlier = new Release(album);
        earlier.setReleaseDate(LocalDate.of(1975, 9, 12));
        earlier.setFormat(ReleaseFormat.VINYL);
        releaseRepository.save(earlier);

        mockMvc.perform(get("/api/albums/{albumId}/releases", album.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].releaseDate").value("1975-09-12"))
            .andExpect(jsonPath("$[1].releaseDate").value("2011-09-23"));
    }

    @Test
    void updateReleaseReplacesResource() throws Exception {
        Album album = albumRepository.save(new Album("Animals"));
        Label label = labelRepository.save(new Label("Harvest"));
        Release release = new Release(album);
        release.setFormat(ReleaseFormat.VINYL);
        release.setMediaCount(1);
        Release saved = releaseRepository.save(release);

        mockMvc.perform(put("/api/releases/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "releaseDate": "1977-01-23",
                                  "countryCode": "GB",
                                  "format": "CD",
                                  "editionDescription": "Remaster",
                                  "catalogNumber": "CDP 7461282",
                                  "barcode": null,
                                  "labelId": %d,
                                  "mediaCount": 1,
                                  "notes": "2011 remaster",
                                  "externalReleaseId": null
                                }
                                """.formatted(label.getId())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.format").value("CD"))
            .andExpect(jsonPath("$.labelName").value("Harvest"))
            .andExpect(jsonPath("$.notes").value("2011 remaster"));
    }

    @Test
    void deleteReleaseReturns204() throws Exception {
        Album album = albumRepository.save(new Album("Meddle"));
        Release release = new Release(album);
        release.setFormat(ReleaseFormat.CD);
        release.setMediaCount(1);
        Release saved = releaseRepository.save(release);

        mockMvc.perform(delete("/api/releases/{id}", saved.getId()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/releases/{id}", saved.getId()))
            .andExpect(status().isNotFound());
    }

    @Test
    void createReleaseRejectsInvalidPayload() throws Exception {
        Album album = albumRepository.save(new Album("Obscured by Clouds"));

        mockMvc.perform(post("/api/albums/{albumId}/releases", album.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                { "format": null, "mediaCount": 0, "countryCode": "GBR" }
                                """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[?(@.field=='format')]").exists())
            .andExpect(jsonPath("$.errors[?(@.field=='mediaCount')]").exists())
            .andExpect(jsonPath("$.errors[?(@.field=='countryCode')]").exists());
    }

    @Test
    void createReleaseRejectsUnknownLabel() throws Exception {
        Album album = albumRepository.save(new Album("More"));

        mockMvc.perform(post("/api/albums/{albumId}/releases", album.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                { "format": "VINYL", "mediaCount": 1, "labelId": 999999 }
                                """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value(containsString("Label not found")));
    }
}
