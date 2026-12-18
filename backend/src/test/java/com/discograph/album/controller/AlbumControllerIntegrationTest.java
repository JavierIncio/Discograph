package com.discograph.album.controller;

import com.discograph.TestcontainersConfiguration;
import com.discograph.album.model.Album;
import com.discograph.album.model.ReleaseType;
import com.discograph.album.model.Track;
import com.discograph.album.repository.AlbumRepository;
import com.discograph.artist.model.Artist;
import com.discograph.artist.model.ArtistRole;
import com.discograph.artist.repository.ArtistRepository;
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
class AlbumControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.update("DELETE FROM collection_album");
        jdbcTemplate.update("DELETE FROM collection");
        jdbcTemplate.update("DELETE FROM release");
        jdbcTemplate.update("DELETE FROM label");
        jdbcTemplate.update("DELETE FROM track_artist");
        jdbcTemplate.update("DELETE FROM track");
        jdbcTemplate.update("DELETE FROM album_artist");
        jdbcTemplate.update("DELETE FROM album_genre");
        jdbcTemplate.update("DELETE FROM album");
        jdbcTemplate.update("DELETE FROM genre");
        jdbcTemplate.update("DELETE FROM artist");
    }

    @Test
    void createAlbumReturns201AndLocation() throws Exception {
        Artist artist = artistRepository.save(new Artist("Pink Floyd"));
        Genre genre = genreRepository.save(new Genre("Progressive Rock"));

        String location = mockMvc.perform(post("/api/albums")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "title": "The Dark Side of the Moon",
                                  "releaseType": "ALBUM",
                                  "originalReleaseDate": "1973-03-01",
                                  "description": "Octavo album de estudio de Pink Floyd.",
                                  "artists": [
                                    { "artistId": %d, "role": "PRIMARY", "displayOrder": 0 }
                                  ],
                                  "genreIds": [%d],
                                  "tracks": [
                                    {
                                      "title": "Speak to Me",
                                      "trackNumber": 1,
                                      "discNumber": 1,
                                      "durationSeconds": 90,
                                      "artists": [
                                        { "artistId": %d, "role": "PRIMARY", "displayOrder": 0 }
                                      ]
                                    }
                                  ]
                                }
                                """.formatted(artist.getId(), genre.getId(), artist.getId())))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/albums/")))
            .andExpect(jsonPath("$.title").value("The Dark Side of the Moon"))
            .andExpect(jsonPath("$.artists[0].name").value("Pink Floyd"))
            .andExpect(jsonPath("$.genres[0].name").value("Progressive Rock"))
            .andExpect(jsonPath("$.tracks[0].title").value("Speak to Me"))
            .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("The Dark Side of the Moon"))
            .andExpect(jsonPath("$.tracks", hasSize(1)));
    }

    @Test
    void getAlbumReturns404WhenMissing() throws Exception {
        mockMvc.perform(get("/api/albums/99999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.title").value("Not found"))
            .andExpect(jsonPath("$.instance").value("/api/albums/99999"));
    }

    @Test
    void listAlbumsSupportsFiltersAndSort() throws Exception {
        Artist artist = artistRepository.save(new Artist("Pink Floyd"));
        Genre genre = genreRepository.save(new Genre("Progressive Rock"));
        Artist otherArtist = artistRepository.save(new Artist("Camel"));
        Genre otherGenre = genreRepository.save(new Genre("Symphonic Rock"));

        Album album1 = new Album("The Dark Side of the Moon");
        album1.setReleaseType(ReleaseType.ALBUM);
        album1.setOriginalReleaseDate(LocalDate.of(1973, 3, 1));
        album1.addArtist(artist, ArtistRole.PRIMARY, 0);
        album1.addGenre(genre);
        albumRepository.save(album1);

        Album album2 = new Album("Wish You Were Here");
        album2.setReleaseType(ReleaseType.ALBUM);
        album2.setOriginalReleaseDate(LocalDate.of(1975, 9, 12));
        album2.addArtist(artist, ArtistRole.PRIMARY, 0);
        album2.addGenre(genre);
        albumRepository.save(album2);

        Album album3 = new Album("Mirage");
        album3.setReleaseType(ReleaseType.ALBUM);
        album3.setOriginalReleaseDate(LocalDate.of(1982, 3, 1));
        album3.addArtist(otherArtist, ArtistRole.PRIMARY, 0);
        album3.addGenre(otherGenre);
        albumRepository.save(album3);

        mockMvc.perform(get("/api/albums")
                .param("search", "pink")
                .param("artistId", artist.getId().toString())
                .param("genreId", genre.getId().toString())
                .param("releaseType", "ALBUM")
                .param("yearFrom", "1970")
                .param("yearTo", "1975")
                .param("sort", "originalReleaseDate,desc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(2)))
            .andExpect(jsonPath("$.content[0].title").value("Wish You Were Here"))
            .andExpect(jsonPath("$.content[1].title").value("The Dark Side of the Moon"))
            .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void listAlbumsRejectsInvalidSortField() throws Exception {
        mockMvc.perform(get("/api/albums").param("sort", "description"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").value("Invalid sort field: 'description'"));
    }

    @Test
    void createAlbumRejectsInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/albums")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "title": "",
                                  "tracks": [
                                    { "title": "x", "trackNumber": 0, "discNumber": 1 }
                                  ]
                                }
                                """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Validation failed"))
            .andExpect(jsonPath("$.errors").isArray())
            .andExpect(jsonPath("$.errors[?(@.field=='title')]").exists())
            .andExpect(jsonPath("$.errors[?(@.field=='tracks[0].trackNumber')]").exists());
    }

    @Test
    void updateAlbumReplacesAggregate() throws Exception {
        Artist artist = artistRepository.save(new Artist("Pink Floyd"));
        Genre genre = genreRepository.save(new Genre("Progressive Rock"));
        Genre altGenre = genreRepository.save(new Genre("Art Rock"));

        Album album = new Album("DSOTM");
        album.addArtist(artist, ArtistRole.PRIMARY, 0);
        album.addGenre(genre);
        Track track = new Track("Old track", 1, 1);
        track.addArtist(artist, ArtistRole.PRIMARY, 0);
        album.addTrack(track);
        Album saved = albumRepository.save(album);

        Long trackId = saved.getTracks().getFirst().getId();

        mockMvc.perform(put("/api/albums/{id}", saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "title": "The Dark Side of the Moon",
                                  "releaseType": "ALBUM",
                                  "originalReleaseDate": "1973-03-01",
                                  "artists": [
                                    { "artistId": %d, "role": "PRIMARY", "displayOrder": 0 }
                                  ],
                                  "genreIds": [%d],
                                  "tracks": [
                                    {
                                      "id": %d,
                                      "title": "Speak to Me",
                                      "trackNumber": 1,
                                      "discNumber": 1,
                                      "durationSeconds": 90,
                                      "artists": [
                                        { "artistId": %d, "role": "PRIMARY", "displayOrder": 0 }
                                      ]
                                    },
                                    {
                                      "title": "Breathe",
                                      "trackNumber": 2,
                                      "discNumber": 1,
                                      "durationSeconds": 163,
                                      "artists": [
                                        { "artistId": %d, "role": "PRIMARY", "displayOrder": 0 }
                                      ]
                                    }
                                  ]
                                }
                                """.formatted(artist.getId(), altGenre.getId(), trackId, artist.getId(), artist.getId())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("The Dark Side of the Moon"))
            .andExpect(jsonPath("$.genres", hasSize(1)))
            .andExpect(jsonPath("$.genres[0].name").value("Art Rock"))
            .andExpect(jsonPath("$.tracks", hasSize(2)))
            .andExpect(jsonPath("$.tracks[0].title").value("Speak to Me"))
            .andExpect(jsonPath("$.tracks[0].id").value(trackId))
            .andExpect(jsonPath("$.tracks[1].title").value("Breathe"));
    }

    @Test
    void deleteAlbumReturns204() throws Exception {
        Album saved = albumRepository.save(new Album("DSOTM"));

        mockMvc.perform(delete("/api/albums/{id}", saved.getId()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/albums/{id}", saved.getId()))
            .andExpect(status().isNotFound());
    }

    @Test
    void listAlbumsSupportsFormatLabelAndCollectionFilters() throws Exception {
        Long labelId = jdbcTemplate.queryForObject("""
            INSERT INTO label (name) VALUES ('Harvest') RETURNING id
            """, Long.class);
        Long otherLabelId = jdbcTemplate.queryForObject("""
            INSERT INTO label (name) VALUES ('Vertigo') RETURNING id
            """, Long.class);

        Album vinylAlbum = albumRepository.save(new Album("Vinyl album"));
        Album cdAlbum = albumRepository.save(new Album("CD album"));

        jdbcTemplate.update("""
            INSERT INTO release (album_id, label_id, format, media_count)
            VALUES (?, ?, 'VINYL', 1)
            """, vinylAlbum.getId(), labelId);
        jdbcTemplate.update("""
            INSERT INTO release (album_id, label_id, format, media_count)
            VALUES (?, ?, 'CD', 1)
            """, cdAlbum.getId(), otherLabelId);

        Long collectionId = jdbcTemplate.queryForObject("""
            INSERT INTO collection (name) VALUES ('Favoritos') RETURNING id
            """, Long.class);
        jdbcTemplate.update("""
            INSERT INTO collection_album (collection_id, album_id, position)
            VALUES (?, ?, 0)
            """, collectionId, vinylAlbum.getId());

        mockMvc.perform(get("/api/albums").param("format", "VINYL"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.content[0].title").value("Vinyl album"));

        mockMvc.perform(get("/api/albums").param("labelId", labelId.toString()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.content[0].title").value("Vinyl album"));

        mockMvc.perform(get("/api/albums").param("collectionId", collectionId.toString()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content", hasSize(1)))
            .andExpect(jsonPath("$.content[0].title").value("Vinyl album"));
    }
}
