package com.discograph.album.dto;

import com.discograph.album.model.ReleaseType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record AlbumRequest(
    @NotBlank @Size(max = 500) String title,
    ReleaseType releaseType,
    LocalDate originalReleaseDate,
    String description,
    String coverImageUrl,
    List<@Valid AlbumArtistRequest> artists,
    List<Long> genreIds,
    List<@Valid TrackRequest> tracks
) {}
