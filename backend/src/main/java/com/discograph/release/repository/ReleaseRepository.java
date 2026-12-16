package com.discograph.release.repository;

import com.discograph.release.model.Release;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReleaseRepository extends JpaRepository<Release, Long> {
    List<Release> findByAlbumIdOrderByReleaseDateAsc(Long albumId);
}
