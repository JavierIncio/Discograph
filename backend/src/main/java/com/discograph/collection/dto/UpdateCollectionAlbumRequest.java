package com.discograph.collection.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateCollectionAlbumRequest(
    @NotNull @Min(0) Integer position,
    String notes
) {
}
