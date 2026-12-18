package com.discograph.collection.repository;

import com.discograph.collection.model.CollectionAlbum;
import com.discograph.collection.model.CollectionAlbumId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CollectionAlbumRepository extends JpaRepository<CollectionAlbum, CollectionAlbumId> {

    @Query("""
        select ca
        from CollectionAlbum ca
        join fetch ca.album
        where ca.collection.id = :collectionId
        order by ca.position asc, ca.addedAt asc, ca.id.albumId asc
        """)
    List<CollectionAlbum> findByCollectionIdWithAlbum(@Param("collectionId") Long collectionId);

    @Query("select max(ca.position) from CollectionAlbum ca where ca.collection.id = :collectionId")
    Optional<Integer> findMaxPositionByCollectionId(@Param("collectionId") Long collectionId);

    boolean existsByIdCollectionIdAndIdAlbumId(Long collectionId, Long albumId);

    Optional<CollectionAlbum> findByIdCollectionIdAndIdAlbumId(Long collectionId, Long albumId);

    long countByIdCollectionId(Long collectionId);
}
