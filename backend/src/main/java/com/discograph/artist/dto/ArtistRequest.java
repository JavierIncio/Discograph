package com.discograph.artist.dto;

import com.discograph.artist.model.ArtistType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Map;

public record ArtistRequest(
    @NotBlank @Size(max = 255) String name,
    @Size(max = 255) String sortName,
    ArtistType artistType,
    LocalDate beginDate,
    LocalDate endDate,
    @Pattern(regexp = "^[A-Za-z]{2}$", message = "Country code must be a valid ISO 3166-1 alpha-2 code")
    String countryCode,
    String biography,
    String imageUrl,
    Map<String, String> externalIds
) {}
