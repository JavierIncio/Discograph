package com.discograph.genre.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenreRequest(
    @NotBlank @Size(max = 120) String name,
    String description,
    Long parentGenreId
) {}
