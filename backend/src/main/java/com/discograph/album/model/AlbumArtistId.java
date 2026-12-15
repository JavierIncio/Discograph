package com.discograph.album.model;

import com.discograph.artist.model.ArtistRole;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class AlbumArtistId implements Serializable {

    @Column(name = "album_id")
    private Long albumId;

    @Column(name = "artist_id")
    private Long artistId;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 20)
    private ArtistRole role;

    protected AlbumArtistId() {}

    public AlbumArtistId(Long albumId, Long artistId, ArtistRole role) {
        this.albumId = albumId;
        this.artistId = artistId;
        this.role = role;
    }

    public Long getAlbumId() {
        return albumId;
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
        if (!(o instanceof AlbumArtistId that)) return false;
        return Objects.equals(albumId, that.albumId)
            && Objects.equals(artistId, that.artistId)
            && role == that.role;
    }

    @Override
    public int hashCode() {
        return Objects.hash(albumId, artistId, role);
    }
}
