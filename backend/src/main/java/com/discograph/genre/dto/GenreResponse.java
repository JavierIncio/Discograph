package com.discograph.genre.dto;

public record GenreResponse(
    Long id,
    String name,
    String description,
    Long parentGenreId
) {}
