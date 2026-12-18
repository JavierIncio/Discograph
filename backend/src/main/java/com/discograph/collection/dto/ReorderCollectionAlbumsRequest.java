package com.discograph.collection.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ReorderCollectionAlbumsRequest(@NotEmpty List<@NotNull Long> albumIds) {
}
