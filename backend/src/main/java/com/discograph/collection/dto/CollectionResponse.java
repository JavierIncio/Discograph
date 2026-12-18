package com.discograph.collection.dto;

import java.time.Instant;
import java.util.List;

public record CollectionResponse(
    Long id,
    String name,
    String description,
    String coverImageUrl,
    Instant createdAt,
    Instant updatedAt,
    List<CollectionAlbumResponse> albums
) {
}
