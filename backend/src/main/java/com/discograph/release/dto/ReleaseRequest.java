package com.discograph.release.dto;

import com.discograph.release.model.ReleaseFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ReleaseRequest(
    LocalDate releaseDate,
    @Pattern(regexp = "(?i)^[a-z]{2}$",
        message = "must be a two-letter ISO 3166-1 alpha-2 country code") String countryCode,
    @NotNull ReleaseFormat format,
    @Size(max = 500) String editionDescription,
    @Size(max = 100) String catalogNumber,
    @Size(max = 64) String barcode,
    Long labelId,
    @NotNull @Min(1) Integer mediaCount,
    String notes,
    @Size(max = 255) String externalReleaseId
) {
}
