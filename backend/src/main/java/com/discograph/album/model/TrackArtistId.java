package com.discograph.album.model;

import com.discograph.artist.model.ArtistRole;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class TrackArtistId implements Serializable {

    @Column(name = "track_id")
    private Long trackId;

    @Column(name = "artist_id")
    private Long artistId;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 20)
    private ArtistRole role;

    protected TrackArtistId() {}

    public TrackArtistId(Long trackId, Long artistId, ArtistRole role) {
        this.trackId = trackId;
        this.artistId = artistId;
        this.role = role;
    }

    public Long getTrackId() {
        return trackId;
    }

    public Long getArtistId() {
        return artistId;
    }

    public ArtistRole getRole() {
        return role;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TrackArtistId that)) return false;
        return Objects.equals(trackId, that.trackId)
            && Objects.equals(artistId, that.artistId)
            && role == that.role;
    }

    @Override
    public int hashCode() {
        return Objects.hash(trackId, artistId, role);
    }
}
