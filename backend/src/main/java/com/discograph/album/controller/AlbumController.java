package com.discograph.album.controller;

import com.discograph.album.dto.AlbumDetail;
import com.discograph.album.dto.AlbumRequest;
import com.discograph.album.dto.AlbumSummary;
import com.discograph.album.model.ReleaseType;
import com.discograph.album.service.AlbumService;
import com.discograph.release.model.ReleaseFormat;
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
@RequestMapping("/api/albums")
public class AlbumController {

    private final AlbumService service;

    public AlbumController(AlbumService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<AlbumSummary> findAll(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) Long artistId,
        @RequestParam(required = false) Long genreId,
        @RequestParam(required = false) ReleaseType releaseType,
        @RequestParam(required = false) Integer yearFrom,
        @RequestParam(required = false) Integer yearTo,
        @RequestParam(required = false) ReleaseFormat format,
        @RequestParam(required = false) Long labelId,
        @RequestParam(required = false) Long collectionId,
        Pageable pageable) {
        return service.findAll(search, artistId, genreId, releaseType, yearFrom, yearTo,
            format, labelId, collectionId, pageable);
    }

    @GetMapping("/{id}")
    public AlbumDetail findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<AlbumDetail> create(@Valid @RequestBody AlbumRequest request) {
        AlbumDetail created = service.create(request);
        return ResponseEntity.created(URI.create("/api/albums/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public AlbumDetail update(@PathVariable Long id, @Valid @RequestBody AlbumRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
