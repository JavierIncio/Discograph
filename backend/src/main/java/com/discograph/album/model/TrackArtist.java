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
@Table(name = "track_artist")
public class TrackArtist {

    @EmbeddedId
    private TrackArtistId id = new TrackArtistId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("trackId")
    @JoinColumn(name = "track_id", nullable = false)
    private Track track;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("artistId")
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    protected TrackArtist() {}

    public TrackArtist(Track track, Artist artist, ArtistRole role, Integer displayOrder) {
        this.id = new TrackArtistId(track.getId(), artist.getId(), role);
        this.track = track;
        this.artist = artist;
        this.displayOrder = displayOrder;
    }

    public TrackArtistId getId() {
        return id;
    }

    public Track getTrack() {
        return track;
    }

    public Artist getArtist() {
        return artist;
    }

    public ArtistRole getRole() {
        return id.getRole();
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}
