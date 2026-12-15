package com.discograph.album.dto;

import com.discograph.album.model.ReleaseType;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record AlbumDetail(
    Long id,
    String title,
    ReleaseType releaseType,
    LocalDate originalReleaseDate,
    String description,
    String coverImageUrl,
    List<AlbumArtistResponse> artists,
    List<GenreRef> genres,
    List<TrackResponse> tracks,
    Instant createdAt,
    Instant updatedAt
) {}
