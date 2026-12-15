package com.discograph.album.model;

import com.discograph.artist.model.Artist;
import com.discograph.artist.model.ArtistRole;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "track")
public class Track {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "album_id", nullable = false)
    private Album album;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "track_number", nullable = false)
    private Integer trackNumber;


    @Column(name = "disc_number", nullable = false)
    private Integer discNumber = 1;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "isrc", length = 12)
    private String isrc;

    @OneToMany(mappedBy = "track", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    private List<TrackArtist> artists = new ArrayList<>();

    protected Track() {}

    public Track(String title, Integer trackNumber, Integer discNumber) {
        this.title = title;
        this.trackNumber = trackNumber;
        this.discNumber = discNumber;
    }

    void setAlbum(Album album) {
        this.album = album;
    }

    public void addArtist(Artist artist, ArtistRole role, int displayOrder) {
        this.artists.add(new TrackArtist(this, artist, role, displayOrder));
    }

    public Long getId() {
        return id;
    }

    public Album getAlbum() {
        return album;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getTrackNumber() {
        return trackNumber;
    }

    public void setTrackNumber(Integer trackNumber) {
        this.trackNumber = trackNumber;
    }

    public Integer getDiscNumber() {
        return discNumber;
    }

    public void setDiscNumber(Integer discNumber) {
        this.discNumber = discNumber;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public String getIsrc() {
        return isrc;
    }

    public void setIsrc(String isrc) {
        this.isrc = isrc;
    }

    public List<TrackArtist> getArtists() {
        return artists;
    }
}
