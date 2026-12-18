package com.discograph.collection.service;

import com.discograph.album.model.Album;
import com.discograph.album.repository.AlbumRepository;
import com.discograph.collection.dto.AddCollectionAlbumRequest;
import com.discograph.collection.dto.CollectionAlbumResponse;
import com.discograph.collection.dto.CollectionRequest;
import com.discograph.collection.dto.CollectionResponse;
import com.discograph.collection.dto.CollectionSummary;
import com.discograph.collection.dto.ReorderCollectionAlbumsRequest;
import com.discograph.collection.dto.UpdateCollectionAlbumRequest;
import com.discograph.collection.model.Collection;
import com.discograph.collection.model.CollectionAlbum;
import com.discograph.collection.repository.CollectionAlbumRepository;
import com.discograph.collection.repository.CollectionRepository;
import com.discograph.shared.exception.BadRequestException;
import com.discograph.shared.exception.ConflictException;
import com.discograph.shared.exception.ResourceNotFoundException;
import com.discograph.shared.web.PageRequests;
import com.discograph.shared.web.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CollectionService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("name", "createdAt", "updatedAt");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.asc("name"));

    private final CollectionRepository collectionRepository;
    private final CollectionAlbumRepository collectionAlbumRepository;
    private final AlbumRepository albumRepository;

    public CollectionService(CollectionRepository collectionRepository,
                             CollectionAlbumRepository collectionAlbumRepository,
                             AlbumRepository albumRepository) {
        this.collectionRepository = collectionRepository;
        this.collectionAlbumRepository = collectionAlbumRepository;
        this.albumRepository = albumRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<CollectionSummary> findAll(String search, Pageable pageable) {
        Pageable validated = PageRequests.of(pageable, SORTABLE_FIELDS, DEFAULT_SORT);
        Page<Collection> result = collectionRepository.findAll(filter(search), validated);
        return PageResponse.from(result, this::toSummary);
    }

    @Transactional(readOnly = true)
    public CollectionResponse findById(Long id) {
        Collection collection = findCollection(id);
        List<CollectionAlbumResponse> albums = collectionAlbumRepository.findByCollectionIdWithAlbum(id).stream()
            .map(this::toAlbumResponse)
            .toList();
        return toResponse(collection, albums);
    }

    @Transactional
    public CollectionResponse create(CollectionRequest request) {
        Collection collection = new Collection(request.name().trim());
        apply(collection, request);
        Collection saved = collectionRepository.save(collection);
        return toResponse(saved, List.of());
    }

    @Transactional
    public CollectionResponse update(Long id, CollectionRequest request) {
        Collection collection = findCollection(id);
        apply(collection, request);
        Collection saved = collectionRepository.save(collection);
        List<CollectionAlbumResponse> albums = collectionAlbumRepository.findByCollectionIdWithAlbum(id).stream()
            .map(this::toAlbumResponse)
            .toList();
        return toResponse(saved, albums);
    }

    @Transactional
    public void delete(Long id) {
        Collection collection = findCollection(id);
        collectionRepository.delete(collection);
    }

    @Transactional
    public CollectionAlbumResponse addAlbum(Long collectionId, AddCollectionAlbumRequest request) {
        Collection collection = findCollection(collectionId);
        Album album = albumRepository.findById(request.albumId())
            .orElseThrow(() -> new BadRequestException("Album not found: " + request.albumId()));

        if (collectionAlbumRepository.existsByIdCollectionIdAndIdAlbumId(collectionId, request.albumId())) {
            throw new ConflictException("Album " + request.albumId() + " is already in collection " + collectionId);
        }

        int nextPosition = collectionAlbumRepository.findMaxPositionByCollectionId(collectionId)
            .map(max -> max + 1)
            .orElse(0);

        CollectionAlbum link = new CollectionAlbum(collection, album, nextPosition, request.notes());
        CollectionAlbum saved = collectionAlbumRepository.save(link);
        return new CollectionAlbumResponse(
            album.getId(),
            album.getTitle(),
            album.getCoverImageUrl(),
            saved.getPosition(),
            saved.getAddedAt(),
            saved.getNotes()
        );
    }

    @Transactional
    public CollectionAlbumResponse updateAlbum(Long collectionId, Long albumId, UpdateCollectionAlbumRequest request) {
        findCollection(collectionId);
        CollectionAlbum link = collectionAlbumRepository.findByIdCollectionIdAndIdAlbumId(collectionId, albumId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Album " + albumId + " not found in collection " + collectionId));

        link.setPosition(request.position());
        link.setNotes(request.notes());
        CollectionAlbum saved = collectionAlbumRepository.save(link);

        Album album = saved.getAlbum();
        return new CollectionAlbumResponse(
            album.getId(),
            album.getTitle(),
            album.getCoverImageUrl(),
            saved.getPosition(),
            saved.getAddedAt(),
            saved.getNotes()
        );
    }

    @Transactional
    public void reorderAlbums(Long collectionId, ReorderCollectionAlbumsRequest request) {
        findCollection(collectionId);
        List<CollectionAlbum> current = collectionAlbumRepository.findByCollectionIdWithAlbum(collectionId);

        List<Long> requested = request.albumIds();
        if (requested.size() != current.size()) {
            throw new BadRequestException("albumIds must contain exactly the albums in the collection");
        }

        Set<Long> requestedSet = new HashSet<>(requested);
        if (requestedSet.size() != requested.size()) {
            throw new BadRequestException("albumIds must not contain duplicates");
        }

        Set<Long> currentSet = current.stream()
            .map(link -> link.getAlbum().getId())
            .collect(Collectors.toSet());
        if (!requestedSet.equals(currentSet)) {
            throw new BadRequestException("albumIds must contain exactly the albums in the collection");
        }

        Map<Long, CollectionAlbum> byAlbumId = current.stream()
            .collect(Collectors.toMap(link -> link.getAlbum().getId(), Function.identity()));

        for (int i = 0; i < requested.size(); i++) {
            byAlbumId.get(requested.get(i)).setPosition(i);
        }
        collectionAlbumRepository.saveAll(current);
    }

    @Transactional
    public void removeAlbum(Long collectionId, Long albumId) {
        findCollection(collectionId);
        CollectionAlbum link = collectionAlbumRepository.findByIdCollectionIdAndIdAlbumId(collectionId, albumId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Album " + albumId + " not found in collection " + collectionId));
        collectionAlbumRepository.delete(link);
    }

    private Collection findCollection(Long id) {
        return collectionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Collection not found: " + id));
    }

    private void apply(Collection collection, CollectionRequest request) {
        collection.setName(request.name().trim());
        collection.setDescription(request.description());
        collection.setCoverImageUrl(request.coverImageUrl());
    }

    private Specification<Collection> filter(String search) {
        return (root, query, cb) -> {
            if (search == null || search.isBlank()) {
                return cb.conjunction();
            }
            String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
            return cb.like(cb.lower(root.get("name")), pattern);
        };
    }

    private CollectionSummary toSummary(Collection collection) {
        return new CollectionSummary(
            collection.getId(),
            collection.getName(),
            collection.getDescription(),
            collection.getCoverImageUrl(),
            collection.getCreatedAt(),
            collection.getUpdatedAt()
        );
    }

    private CollectionResponse toResponse(Collection collection, List<CollectionAlbumResponse> albums) {
        return new CollectionResponse(
            collection.getId(),
            collection.getName(),
            collection.getDescription(),
            collection.getCoverImageUrl(),
            collection.getCreatedAt(),
            collection.getUpdatedAt(),
            albums
        );
    }

    private CollectionAlbumResponse toAlbumResponse(CollectionAlbum link) {
        Album album = link.getAlbum();
        return new CollectionAlbumResponse(
            album.getId(),
            album.getTitle(),
            album.getCoverImageUrl(),
            link.getPosition(),
            link.getAddedAt(),
            link.getNotes()
        );
    }
}
