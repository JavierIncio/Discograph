package com.discograph.genre.controller;

import com.discograph.TestcontainersConfiguration;
import com.discograph.genre.model.Genre;
import com.discograph.genre.repository.GenreRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class GenreControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM release");
        jdbcTemplate.update("DELETE FROM album_genre");
        jdbcTemplate.update("DELETE FROM album");
        jdbcTemplate.update("DELETE FROM genre");
    }

    @Test
    void createGenreReturns201AndLocation() throws Exception {
        String location = mockMvc.perform(post("/api/genres")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "name": "Progressive Rock",
                                  "description": "Rock progresivo.",
                                  "parentGenreId": null
                                }
                                """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/genres/")))
            .andExpect(jsonPath("$.name").value("Progressive Rock"))
            .andExpect(jsonPath("$.description").value("Rock progresivo."))
            .andExpect(jsonPath("$.parentGenreId").isEmpty())
            .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Progressive Rock"));
    }

    @Test
    void listGenresSupportsSearchAndSort() throws Exception {
        genreRepository.save(new Genre("Electronic"));
        genreRepository.save(new Genre("Progressive Rock"));
        genreRepository.save(new Genre("Art Rock"));

        mockMvc.perform(get("/api/genres")
                .param("search", "rock")
                .param("sort", "name,asc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(2)))
            .andExpect(jsonPath("$.content[0].name").value("Art Rock"))
            .andExpect(jsonPath("$.content[1].name").value("Progressive Rock"))
            .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void createGenreRejectsDuplicateNameIgnoringCase() throws Exception {
        genreRepository.save(new Genre("Progressive Rock"));

        mockMvc.perform(post("/api/genres")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                { "name": " progressive rock " }
                                """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void createGenreRejectsUnknownParent() throws Exception {
        mockMvc.perform(post("/api/genres")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "name": "Symphonic Prog",
                                  "parentGenreId": 99999
                                }
                                """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").value("Parent genre not found: 99999"));
    }

    @Test
    void createGenreRejectsBlankName() throws Exception {
        mockMvc.perform(post("/api/genres")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                { "name": "   " }
                                """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors[?(@.field=='name')]").exists());
    }

    @Test
    void updateGenreReplacesResource() throws Exception {
        Genre parent = genreRepository.save(new Genre("Rock"));
        Genre genre = genreRepository.save(new Genre("Progressive Rock"));

        mockMvc.perform(put("/api/genres/{id}", genre.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "name": "Canterbury Scene",
                                  "description": "Escena de Canterbury.",
                                  "parentGenreId": %d
                                }
                                """.formatted(parent.getId())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Canterbury Scene"))
            .andExpect(jsonPath("$.description").value("Escena de Canterbury."))
            .andExpect(jsonPath("$.parentGenreId").value(parent.getId()));
    }

    @Test
    void updateGenreRejectsDuplicateNameIgnoringCase() throws Exception {
        genreRepository.save(new Genre("Rock"));
        Genre genre = genreRepository.save(new Genre("Pop"));

        mockMvc.perform(put("/api/genres/{id}", genre.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                { "name": " rock " }
                                """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void updateGenreRejectsSelfAsParent() throws Exception {
        Genre genre = genreRepository.save(new Genre("Rock"));

        mockMvc.perform(put("/api/genres/{id}", genre.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "name": "Rock",
                                  "parentGenreId": %d
                                }
                                """.formatted(genre.getId())))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail").value("Genre cannot be its own parent"));
    }

    @Test
    void deleteGenreReturns204() throws Exception {
        Genre genre = genreRepository.save(new Genre("Rock"));

        mockMvc.perform(delete("/api/genres/{id}", genre.getId()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/genres/{id}", genre.getId()))
            .andExpect(status().isNotFound());
    }

    @Test
    void deleteGenreReturns409WhenLinkedToAlbum() throws Exception {
        Genre genre = genreRepository.save(new Genre("Rock"));
        Long albumId = jdbcTemplate.queryForObject("""
            INSERT INTO album (title, release_type)
            VALUES ('The Dark Side of the Moon', 'ALBUM')
            RETURNING id
            """, Long.class);
        jdbcTemplate.update("""
            INSERT INTO album_genre (album_id, genre_id)
            VALUES (?, ?)
            """, albumId, genre.getId());

        mockMvc.perform(delete("/api/genres/{id}", genre.getId()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));
    }
}
