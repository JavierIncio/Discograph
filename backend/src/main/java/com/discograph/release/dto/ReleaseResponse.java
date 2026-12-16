package com.discograph.release.dto;

import com.discograph.release.model.ReleaseFormat;

import java.time.LocalDate;

public record ReleaseResponse(
    Long id,
    Long albumId,
    LocalDate releaseDate,
    String countryCode,
    ReleaseFormat format,
    String editionDescription,
    String catalogNumber,
    String barcode,
    Long labelId,
    String labelName,
    Integer mediaCount,
    String notes,
    String externalReleaseId
) {
}
