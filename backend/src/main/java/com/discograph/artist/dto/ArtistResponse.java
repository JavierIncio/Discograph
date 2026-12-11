package com.discograph.artist.dto;

import com.discograph.artist.model.ArtistType;

import java.time.LocalDate;
import java.util.Map;

public record ArtistResponse(
    Long id,
    String name,
    String sortName,
    ArtistType artistType,
    LocalDate beginDate,
    LocalDate endDate,
    String countryCode,
    String biography,
    String imageUrl,
    Map<String, String> externalIds
) {}
