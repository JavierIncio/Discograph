package com.discograph.artist.repository;

import com.discograph.TestcontainersConfiguration;
import com.discograph.artist.model.Artist;
import com.discograph.artist.model.ArtistType;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
public class ArtistRepositoryIntegrationTest {

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsArtistWithJsonExternalIdsAndTimestamps() {
        Artist artist = new Artist("Pink Floyd");
        artist.setSortName("Pink Floyd");
        artist.setArtistType(ArtistType.GROUP);
        artist.setBeginDate(java.time.LocalDate.of(1965, 1, 1));
        artist.setCountryCode("GB");
        artist.setBiography("Banda británica de rock progresivo.");
        artist.setExternalIds(Map.of("musicbrainz", "83d91898-7763-47d7-b03b-b92132375c47"));

        Artist saved = artistRepository.saveAndFlush(artist);
        entityManager.clear();

        Artist found = artistRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getName()).isEqualTo("Pink Floyd");
        assertThat(found.getArtistType()).isEqualTo(ArtistType.GROUP);
        assertThat(found.getBeginDate()).isEqualTo(LocalDate.of(1965, 1, 1));
        assertThat(found.getCountryCode()).isEqualTo("GB");
        assertThat(found.getExternalIds()).containsEntry("musicbrainz", "83d91898-7763-47d7-b03b-b92132375c47");
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isNotNull();
    }

    @Test
    void defaultsArtistTypeToOther() {
        Artist saved = artistRepository.saveAndFlush(new Artist("Unknown Artist"));
        entityManager.clear();

        Artist found = artistRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getArtistType()).isEqualTo(ArtistType.OTHER);
        assertThat(found.getSortName()).isNull();
        assertThat(found.getExternalIds()).isEmpty();
    }
}
