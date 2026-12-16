package com.discograph.release.repository;

import com.discograph.TestcontainersConfiguration;
import com.discograph.album.model.Album;
import com.discograph.album.repository.AlbumRepository;
import com.discograph.label.model.Label;
import com.discograph.label.repository.LabelRepository;
import com.discograph.release.model.Release;
import com.discograph.release.model.ReleaseFormat;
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
class ReleaseRepositoryIntegrationTest {

    @Autowired
    private ReleaseRepository releaseRepository;

    @Autowired
    private AlbumRepository albumRepository;

    @Autowired
    private LabelRepository labelRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsReleaseWithAlbumAndLabel() {
        Album album = albumRepository.save(new Album("The Dark Side of the Moon"));
        Label label = labelRepository.save(new Label("Harvest"));

        Release release = new Release(album);
        release.setReleaseDate(LocalDate.of(1973, 3, 1));
        release.setCountryCode("GB");
        release.setFormat(ReleaseFormat.VINYL);
        release.setEditionDescription("UK first press");
        release.setCatalogNumber("SHVL 804");
        release.setBarcode("5099902987613");
        release.setLabel(label);
        release.setMediaCount(1);
        release.setNotes("Gatefold sleeve");
        release.setExternalReleaseId("mb-123");

        Release saved = releaseRepository.saveAndFlush(release);
        entityManager.clear();

        Release found = releaseRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getAlbum().getTitle()).isEqualTo("The Dark Side of the Moon");
        assertThat(found.getLabel().getName()).isEqualTo("Harvest");
        assertThat(found.getReleaseDate()).isEqualTo(LocalDate.of(1973, 3, 1));
        assertThat(found.getCountryCode()).isEqualTo("GB");
        assertThat(found.getFormat()).isEqualTo(ReleaseFormat.VINYL);
        assertThat(found.getEditionDescription()).isEqualTo("UK first press");
        assertThat(found.getCatalogNumber()).isEqualTo("SHVL 804");
        assertThat(found.getBarcode()).isEqualTo("5099902987613");
        assertThat(found.getMediaCount()).isEqualTo(1);
        assertThat(found.getNotes()).isEqualTo("Gatefold sleeve");
        assertThat(found.getExternalReleaseId()).isEqualTo("mb-123");
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isNotNull();
    }
}
