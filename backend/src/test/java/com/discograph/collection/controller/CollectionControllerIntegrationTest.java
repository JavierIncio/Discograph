package com.discograph.collection.controller;

import com.discograph.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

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
class CollectionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM collection_album");
        jdbcTemplate.update("DELETE FROM collection");
        jdbcTemplate.update("DELETE FROM track_artist");
        jdbcTemplate.update("DELETE FROM track");
        jdbcTemplate.update("DELETE FROM album_genre");
        jdbcTemplate.update("DELETE FROM album_artist");
        jdbcTemplate.update("DELETE FROM release");
        jdbcTemplate.update("DELETE FROM album");
        jdbcTemplate.update("DELETE FROM artist");
        jdbcTemplate.update("DELETE FROM label");
        jdbcTemplate.update("DELETE FROM genre");
    }

    @Test
    void createCollectionReturns201AndLocation() throws Exception {
        String location = mockMvc.perform(post("/api/collections")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Favoritos",
                      "description": "Discos que no me canso de escuchar.",
                      "coverImageUrl": null
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/collections/")))
            .andExpect(jsonPath("$.name").value("Favoritos"))
            .andExpect(jsonPath("$.albums", hasSize(0)))
            .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Favoritos"));
    }

    @Test
    void listCollectionsSupportsSearchAndSort() throws Exception {
        insertCollection("B collection");
        insertCollection("A collection");

        mockMvc.perform(get("/api/collections").param("sort", "name,asc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(2)))
            .andExpect(jsonPath("$.content[0].name").value("A collection"))
            .andExpect(jsonPath("$.content[1].name").value("B collection"));

        mockMvc.perform(get("/api/collections").param("search", "a coll"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.content[0].name").value("A collection"));
    }

    @Test
    void updateAndDeleteCollection() throws Exception {
        Long id = insertCollection("Favoritos");

        mockMvc.perform(put("/api/collections/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Imprescindibles",
                      "description": "Actualizada",
                      "coverImageUrl": "https://example.com/c.jpg"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Imprescindibles"))
            .andExpect(jsonPath("$.description").value("Actualizada"));

        mockMvc.perform(delete("/api/collections/{id}", id))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/collections/{id}", id))
            .andExpect(status().isNotFound());
    }

    @Test
    void addUpdateReorderAndRemoveAlbumsInCollection() throws Exception {
        Long collectionId = insertCollection("Favoritos");
        Long albumA = insertAlbum("A album");
        Long albumB = insertAlbum("B album");
        Long albumC = insertAlbum("C album");

        mockMvc.perform(post("/api/collections/{id}/albums", collectionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"albumId\": %d, \"notes\": \"primero\"}".formatted(albumA)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.albumId").value(albumA))
            .andExpect(jsonPath("$.position").value(0))
            .andExpect(jsonPath("$.notes").value("primero"));

        mockMvc.perform(post("/api/collections/{id}/albums", collectionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"albumId\": %d}".formatted(albumB)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.position").value(1));

        mockMvc.perform(post("/api/collections/{id}/albums", collectionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"albumId\": %d}".formatted(albumC)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.position").value(2));

        mockMvc.perform(put("/api/collections/{id}/albums/{albumId}", collectionId, albumB)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"position\": 5, \"notes\": \"editada\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.albumId").value(albumB))
            .andExpect(jsonPath("$.position").value(5))
            .andExpect(jsonPath("$.notes").value("editada"));

        mockMvc.perform(put("/api/collections/{id}/albums/order", collectionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"albumIds\": [%d, %d, %d]}".formatted(albumC, albumA, albumB)))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/collections/{id}", collectionId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.albums", hasSize(3)))
            .andExpect(jsonPath("$.albums[0].albumId").value(albumC))
            .andExpect(jsonPath("$.albums[0].position").value(0))
            .andExpect(jsonPath("$.albums[1].albumId").value(albumA))
            .andExpect(jsonPath("$.albums[1].position").value(1))
            .andExpect(jsonPath("$.albums[2].albumId").value(albumB))
            .andExpect(jsonPath("$.albums[2].position").value(2));

        mockMvc.perform(delete("/api/collections/{id}/albums/{albumId}", collectionId, albumA))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/collections/{id}", collectionId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.albums", hasSize(2)))
            .andExpect(jsonPath("$.albums[0].albumId").value(albumC))
            .andExpect(jsonPath("$.albums[1].albumId").value(albumB));
    }

    @Test
    void addAlbumRejectsDuplicateAndMissingAlbum() throws Exception {
        Long collectionId = insertCollection("Favoritos");
        Long albumId = insertAlbum("A album");

        mockMvc.perform(post("/api/collections/{id}/albums", collectionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"albumId\": %d}".formatted(albumId)))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/collections/{id}/albums", collectionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"albumId\": %d}".formatted(albumId)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));

        mockMvc.perform(post("/api/collections/{id}/albums", collectionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"albumId\": 999999}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void reorderRejectsInvalidAlbumSet() throws Exception {
        Long collectionId = insertCollection("Favoritos");
        Long albumA = insertAlbum("A album");
        Long albumB = insertAlbum("B album");

        mockMvc.perform(post("/api/collections/{id}/albums", collectionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"albumId\": %d}".formatted(albumA)))
            .andExpect(status().isCreated());
        mockMvc.perform(post("/api/collections/{id}/albums", collectionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"albumId\": %d}".formatted(albumB)))
            .andExpect(status().isCreated());

        mockMvc.perform(put("/api/collections/{id}/albums/order", collectionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"albumIds\": [%d]}".formatted(albumA)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(put("/api/collections/{id}/albums/order", collectionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"albumIds\": [%d, %d]}".formatted(albumA, albumA)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createCollectionRejectsBlankName() throws Exception {
        mockMvc.perform(post("/api/collections")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"   \"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors[?(@.field=='name')]").exists());
    }

    private Long insertCollection(String name) {
        return jdbcTemplate.queryForObject("""
            INSERT INTO collection (name)
            VALUES (?)
            RETURNING id
            """, Long.class, name);
    }

    private Long insertAlbum(String title) {
        return jdbcTemplate.queryForObject("""
            INSERT INTO album (title, release_type)
            VALUES (?, 'ALBUM')
            RETURNING id
            """, Long.class, title);
    }
}
