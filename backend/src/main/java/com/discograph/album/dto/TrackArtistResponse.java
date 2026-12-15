package com.discograph.album.dto;

import com.discograph.artist.model.ArtistRole;

public record TrackArtistResponse(
    Long artistId,
    String name,
    ArtistRole role,
    Integer displayOrder
) {}
