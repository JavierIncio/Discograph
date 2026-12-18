package com.discograph.collection.dto;

import jakarta.validation.constraints.NotNull;

public record AddCollectionAlbumRequest(
    @NotNull Long albumId,
    String notes
) {
}
