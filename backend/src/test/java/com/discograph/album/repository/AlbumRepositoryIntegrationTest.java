package com.discograph.album.repository;

import com.discograph.TestcontainersConfiguration;
import com.discograph.album.model.Album;
import com.discograph.album.model.AlbumArtist;
import com.discograph.artist.model.ArtistRole;
import com.discograph.album.model.ReleaseType;
import com.discograph.album.model.Track;
import com.discograph.artist.model.Artist;
import com.discograph.artist.repository.ArtistRepository;
import com.discograph.genre.model.Genre;
import com.discograph.genre.repository.GenreRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class AlbumRepositoryIntegrationTest {

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsAlbumWithPrimaryArtist() {
        Artist artist = artistRepository.save(new Artist("Pink Floyd"));

        Album album = new Album("The Dark Side of the Moon");
        album.setReleaseType(ReleaseType.ALBUM);
        album.setOriginalReleaseDate(LocalDate.of(1973, 3, 1));
        album.setDescription("Octavo álbum de estudio de Pink Floyd.");
        album.addArtist(artist, ArtistRole.PRIMARY, 0);

        Album saved = albumRepository.saveAndFlush(album);
        entityManager.clear();

        Album found = albumRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getTitle()).isEqualTo("The Dark Side of the Moon");
        assertThat(found.getReleaseType()).isEqualTo(ReleaseType.ALBUM);
        assertThat(found.getOriginalReleaseDate()).isEqualTo(LocalDate.of(1973, 3, 1));
        assertThat(found.getDescription()).isEqualTo("Octavo álbum de estudio de Pink Floyd.");
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isNotNull();
        assertThat(found.getArtists()).hasSize(1);

        AlbumArtist credit = found.getArtists().getFirst();

        assertThat(credit.getArtist().getName()).isEqualTo("Pink Floyd");
        assertThat(credit.getRole()).isEqualTo(ArtistRole.PRIMARY);
        assertThat(credit.getDisplayOrder()).isZero();
    }

    @Test
    void persistsAlbumAggregateWithTracksGenresAndCredits() {
        Artist artist = artistRepository.save(new Artist("Pink Floyd"));
        Genre genre = genreRepository.save(new Genre("Progressive Rock"));

        Album album = new Album("The Dark Side of the Moon");
        album.addArtist(artist, ArtistRole.PRIMARY, 0);
        album.addGenre(genre);

        Track track = new Track("Speak to Me", 1, 1);
        track.setDurationSeconds(90);
        track.addArtist(artist, ArtistRole.PRIMARY, 0);
        album.addTrack(track);

        Album saved = albumRepository.saveAndFlush(album);
        entityManager.clear();

        Album found = albumRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getGenres()).extracting(Genre::getName).containsExactly("Progressive Rock");
        assertThat(found.getTracks()).hasSize(1);

        Track foundTrack = found.getTracks().getFirst();
        assertThat(foundTrack.getTitle()).isEqualTo("Speak to Me");
        assertThat(foundTrack.getTrackNumber()).isEqualTo(1);
        assertThat(foundTrack.getDiscNumber()).isEqualTo(1);
        assertThat(foundTrack.getDurationSeconds()).isEqualTo(90);
        assertThat(foundTrack.getArtists()).hasSize(1);
        assertThat(foundTrack.getArtists().getFirst().getArtist().getName()).isEqualTo("Pink Floyd");
        assertThat(foundTrack.getArtists().getFirst().getRole()).isEqualTo(ArtistRole.PRIMARY);
    }
}
