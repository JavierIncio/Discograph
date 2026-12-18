package com.discograph.collection.controller;

import com.discograph.collection.dto.AddCollectionAlbumRequest;
import com.discograph.collection.dto.CollectionAlbumResponse;
import com.discograph.collection.dto.CollectionRequest;
import com.discograph.collection.dto.CollectionResponse;
import com.discograph.collection.dto.CollectionSummary;
import com.discograph.collection.dto.ReorderCollectionAlbumsRequest;
import com.discograph.collection.dto.UpdateCollectionAlbumRequest;
import com.discograph.collection.service.CollectionService;
import com.discograph.shared.web.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/collections")
public class CollectionController {

    private final CollectionService service;

    public CollectionController(CollectionService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<CollectionSummary> findAll(
        @RequestParam(required = false) String search,
        Pageable pageable) {
        return service.findAll(search, pageable);
    }

    @GetMapping("/{id}")
    public CollectionResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<CollectionResponse> create(@Valid @RequestBody CollectionRequest request) {
        CollectionResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/collections/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public CollectionResponse update(@PathVariable Long id, @Valid @RequestBody CollectionRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/{id}/albums")
    public ResponseEntity<CollectionAlbumResponse> addAlbum(
        @PathVariable Long id,
        @Valid @RequestBody AddCollectionAlbumRequest request) {
        CollectionAlbumResponse created = service.addAlbum(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}/albums/{albumId}")
    public CollectionAlbumResponse updateAlbum(
        @PathVariable Long id,
        @PathVariable Long albumId,
        @Valid @RequestBody UpdateCollectionAlbumRequest request) {
        return service.updateAlbum(id, albumId, request);
    }

    @PutMapping("/{id}/albums/order")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reorderAlbums(@PathVariable Long id, @Valid @RequestBody ReorderCollectionAlbumsRequest request) {
        service.reorderAlbums(id, request);
    }

    @DeleteMapping("/{id}/albums/{albumId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAlbum(@PathVariable Long id, @PathVariable Long albumId) {
        service.removeAlbum(id, albumId);
    }
}
