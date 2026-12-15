package com.discograph.album.dto;

import com.discograph.album.model.ReleaseType;

import java.time.LocalDate;
import java.util.List;

public record AlbumSummary(
    Long id,
    String title,
    ReleaseType releaseType,
    LocalDate originalReleaseDate,
    String coverImageUrl,
    List<AlbumArtistResponse> artists,
    List<GenreRef> genres
) {}
