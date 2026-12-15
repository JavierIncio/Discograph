package com.discograph.album.model;

import com.discograph.artist.model.Artist;
import com.discograph.artist.model.ArtistRole;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "album_artist")
public class AlbumArtist {

    @EmbeddedId
    private AlbumArtistId id = new AlbumArtistId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("albumId")
    @JoinColumn(name = "album_id", nullable = false)
    private Album album;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("artistId")
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    protected AlbumArtist() {}

    public AlbumArtist(Album album, Artist artist, ArtistRole role, Integer displayOrder) {
        this.id = new AlbumArtistId(album.getId(), artist.getId(), role);
        this.album = album;
        this.artist = artist;
        this.displayOrder = displayOrder;
    }

    public AlbumArtistId getId() {
        return id;
    }

    public Album getAlbum() {
        return album;
    }

    public Artist getArtist() {
        return artist;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public ArtistRole getRole() {
        return id.getRole();
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}
