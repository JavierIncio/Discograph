package com.discograph.artist.controller;

import com.discograph.TestcontainersConfiguration;
import com.discograph.artist.model.Artist;
import com.discograph.artist.model.ArtistType;
import com.discograph.artist.repository.ArtistRepository;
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
public class ArtistControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ArtistRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM album_artist");
        jdbcTemplate.update("DELETE FROM album");
        jdbcTemplate.update("DELETE FROM artist");
    }

    @Test
    void createArtistReturns201AndLocation() throws Exception {
        String location = mockMvc.perform(post("/api/artists")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "name": "Pink Floyd",
                                  "sortName": "Pink Floyd",
                                  "artistType": "GROUP",
                                  "beginDate": "1965-01-01",
                                  "countryCode": "gb",
                                  "biography": "Banda británica de rock progresivo.",
                                  "externalIds": { "musicbrainz": "83d91898-7763-47d7-b03b-b92132375c47" }
                                }
                                """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/artists/")))
            .andExpect(jsonPath("$.name").value("Pink Floyd"))
            .andExpect(jsonPath("$.artistType").value("GROUP"))
            .andExpect(jsonPath("$.countryCode").value("GB"))
            .andExpect(jsonPath("$.externalIds.musicbrainz").value("83d91898-7763-47d7-b03b-b92132375c47"))
            .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Pink Floyd"))
            .andExpect(jsonPath("$.countryCode").value("GB"));
    }

    @Test
    void getArtistReturns404WhenMissing() throws Exception {
        mockMvc.perform(get("/api/artists/99999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.title").value("Not found"))
            .andExpect(jsonPath("$.instance").value("/api/artists/99999"));
    }

    @Test
    void listArtistsSupportsSearchArtistTypeAndSort() throws Exception {
        repository.save(artist("Pink Floyd", "Pink Floyd", ArtistType.GROUP));
        repository.save(artist("King Crimson", "King Crimson", ArtistType.GROUP));
        repository.save(artist("Vangelis", "Vangelis", ArtistType.PERSON));

        mockMvc.perform(get("/api/artists")
                .param("search", "pink")
                .param("artistType", "GROUP")
                .param("sort", "name,asc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.content[0].name").value("Pink Floyd"))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(20))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void listArtistsRejectsInvalidSortField() throws Exception {
        mockMvc.perform(get("/api/artists").param("sort", "biography"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").value("Invalid sort field: 'biography'"));
    }

    @Test
    void createArtistRejectsInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/artists")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "name": "",
                                  "countryCode": "GBR"
                                }
                                """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Validation failed"))
            .andExpect(jsonPath("$.errors").isArray())
            .andExpect(jsonPath("$.errors[?(@.field=='name')]").exists())
            .andExpect(jsonPath("$.errors[?(@.field=='countryCode')]").exists());
    }

    @Test
    void updateArtistReplacesResource() throws Exception {
        Artist saved = repository.save(artist("Pink Floyd", "Pink Floyd", ArtistType.GROUP));

        mockMvc.perform(put("/api/artists/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "name": "Pink Floyd",
                                  "sortName": "Floyd, Pink",
                                  "artistType": "GROUP",
                                  "beginDate": "1965-01-01",
                                  "endDate": "2014-01-01",
                                  "countryCode": "GB"
                                }
                                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(saved.getId()))
            .andExpect(jsonPath("$.sortName").value("Floyd, Pink"))
            .andExpect(jsonPath("$.endDate").value("2014-01-01"))
            .andExpect(jsonPath("$.biography").doesNotExist());
    }

    @Test
    void deleteArtistReturns204() throws Exception {
        Artist saved = repository.save(artist("Pink Floyd", "Pink Floyd", ArtistType.GROUP));

        mockMvc.perform(delete("/api/artists/{id}", saved.getId()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/artists/{id}", saved.getId()))
            .andExpect(status().isNotFound());
    }

    @Test
    void deleteArtistReturns409WhenReferencedByAlbum() throws Exception {
        Artist saved = repository.save(artist("Pink Floyd", "Pink Floyd", ArtistType.GROUP));
        Long albumId = jdbcTemplate.queryForObject(
            "INSERT INTO album (title, release_type) VALUES ('The Dark Side of the Moon', 'ALBUM') RETURNING id",
            Long.class);
        jdbcTemplate.update(
            "INSERT INTO album_artist (album_id, artist_id, role, display_order) VALUES (?, ?, 'PRIMARY', 0)",
            albumId, saved.getId());

        mockMvc.perform(delete("/api/artists/{id}", saved.getId()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.title").value("Conflict"));
    }

    private static Artist artist(String name, String sortName, ArtistType type) {
        Artist artist = new Artist(name);
        artist.setSortName(sortName);
        artist.setArtistType(type);
        return artist;
    }
}
