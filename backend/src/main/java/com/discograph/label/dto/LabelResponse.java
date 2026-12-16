package com.discograph.label.dto;

public record LabelResponse(
    Long id,
    String name,
    String countryCode,
    String website,
    String description
) {}
