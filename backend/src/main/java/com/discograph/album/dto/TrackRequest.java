package com.discograph.album.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TrackRequest(
    Long id,
    @NotBlank @Size(max = 500) String title,
    @NotNull @Min(1) Integer trackNumber,
    @NotNull @Min(1) Integer discNumber,
    @Positive Integer durationSeconds,
    @Size(max = 12) String isrc,
    List<@Valid TrackArtistRequest> artists
) {}
