package com.discograph.album.dto;

import java.util.List;

public record TrackResponse(
    Long id,
    String title,
    Integer trackNumber,
    Integer discNumber,
    Integer durationSeconds,
    String isrc,
    List<TrackArtistResponse> artists
) {}
