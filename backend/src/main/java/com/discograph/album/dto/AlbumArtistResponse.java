package com.discograph.album.dto;

import com.discograph.artist.model.ArtistRole;

public record AlbumArtistResponse(
    Long artistId,
    String name,
    ArtistRole role,
    Integer displayOrder
) {}
