package com.discograph.album.dto;

import com.discograph.artist.model.ArtistRole;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TrackArtistRequest(
    @NotNull Long artistId,
    ArtistRole role,
    @Min(0) Integer displayOrder
) {
}
