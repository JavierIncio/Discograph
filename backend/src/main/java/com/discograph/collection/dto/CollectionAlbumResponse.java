package com.discograph.collection.dto;

import java.time.Instant;

public record CollectionAlbumResponse(
    Long albumId,
    String title,
    String coverImageUrl,
    Integer position,
    Instant addedAt,
    String notes
) {
}
