package com.discograph.collection.dto;

import java.time.Instant;

public record CollectionSummary(
    Long id,
    String name,
    String description,
    String coverImageUrl,
    Instant createdAt,
    Instant updatedAt
) {
}
