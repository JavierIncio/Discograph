package com.discograph.label.repository;

import com.discograph.TestcontainersConfiguration;
import com.discograph.label.model.Label;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class LabelRepositoryIntegrationTest {

    @Autowired
    private LabelRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsLabel() {
        Label label = new Label("Harvest");
        label.setCountryCode("GB");
        label.setWebsite("https://example.com/harvest");
        label.setDescription("British record label.");

        Label saved = repository.saveAndFlush(label);
        entityManager.clear();

        Label found = repository.findById(saved.getId()).orElseThrow();

        assertThat(found.getName()).isEqualTo("Harvest");
        assertThat(found.getCountryCode()).isEqualTo("GB");
        assertThat(found.getWebsite()).isEqualTo("https://example.com/harvest");
        assertThat(found.getDescription()).isEqualTo("British record label.");
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isNotNull();
    }
}
