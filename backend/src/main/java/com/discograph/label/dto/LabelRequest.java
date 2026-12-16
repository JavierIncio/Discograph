package com.discograph.label.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LabelRequest(
    @NotBlank @Size(max = 255) String name,
    @Pattern(regexp = "(?i)^[a-z]{2}$",
        message = "must be a two-letter ISO 3166-1 alpha-2 country code") String countryCode,
    String website,
    String description
) {}
