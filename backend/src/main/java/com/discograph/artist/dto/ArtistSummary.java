package com.discograph.artist.dto;

import com.discograph.artist.model.ArtistType;

import java.time.LocalDate;

public record ArtistSummary(
    Long id,
    String name,
    String sortName,
    ArtistType artistType,
    LocalDate beginDate,
    LocalDate endDate,
    String countryCode
) {}
