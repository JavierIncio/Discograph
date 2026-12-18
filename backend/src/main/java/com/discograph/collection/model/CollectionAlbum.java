package com.discograph.collection.model;

import com.discograph.album.model.Album;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "collection_album")
public class CollectionAlbum {

    @EmbeddedId
    private CollectionAlbumId id = new CollectionAlbumId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("collectionId")
    @JoinColumn(name = "collection_id", nullable = false)
    private Collection collection;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("albumId")
    @JoinColumn(name = "album_id", nullable = false)
    private Album album;

    @CreationTimestamp
    @Column(name = "added_at", nullable = false, updatable = false)
    private Instant addedAt;

    @Column(name = "position", nullable = false)
    private Integer position = 0;

    @Column(name = "notes")
    private String notes;

    protected CollectionAlbum() {}

    public CollectionAlbum(Collection collection, Album album, Integer position, String notes) {
        this.id = new CollectionAlbumId(collection.getId(), album.getId());
        this.collection = collection;
        this.album = album;
        this.position = position;
        this.notes = notes;
    }

    public CollectionAlbumId getId() { return id; }

    public Collection getCollection() { return collection; }

    public Album getAlbum() { return album; }

    public Instant getAddedAt() { return addedAt; }

    public Integer getPosition() { return position; }

    public void setPosition(Integer position) { this.position = position; }

    public String getNotes() { return notes; }

    public void setNotes(String notes) { this.notes = notes; }
}
