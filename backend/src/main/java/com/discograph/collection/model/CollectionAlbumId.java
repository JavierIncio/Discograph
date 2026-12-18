package com.discograph.collection.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class CollectionAlbumId implements Serializable {

    @Column(name = "collection_id")
    private Long collectionId;

    @Column(name = "album_id")
    private Long albumId;

    protected CollectionAlbumId() {}

    public CollectionAlbumId(Long collectionId, Long albumId) {
        this.collectionId = collectionId;
        this.albumId = albumId;
    }

    public Long getCollectionId() { return collectionId; }

    public Long getAlbumId() { return albumId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CollectionAlbumId that)) return false;
        return Objects.equals(collectionId, that.collectionId)
            && Objects.equals(albumId, that.albumId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(collectionId, albumId);
    }
}
