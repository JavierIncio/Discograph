package com.discograph.artist.controller;

import com.discograph.album.dto.AlbumSummary;
import com.discograph.album.service.AlbumService;
import com.discograph.artist.dto.ArtistRequest;
import com.discograph.artist.dto.ArtistResponse;
import com.discograph.artist.dto.ArtistSummary;
import com.discograph.artist.model.ArtistType;
import com.discograph.artist.service.ArtistService;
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
@RequestMapping("/api/artists")
public class ArtistController {

    private final ArtistService artistService;
    private final AlbumService albumService;

    public ArtistController(ArtistService artistService, AlbumService albumService) {
        this.artistService = artistService;
        this.albumService = albumService;
    }

    @GetMapping
    public PageResponse<ArtistSummary> findAll(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) ArtistType artistType,
        Pageable pageable) {
        return artistService.findAll(search, artistType, pageable);
    }

    @GetMapping("/{id}")
    public ArtistResponse findById(@PathVariable Long id) {
        return artistService.findById(id);
    }

    @GetMapping("/{id}/albums")
    public PageResponse<AlbumSummary> findAlbums(@PathVariable Long id, Pageable pageable) {
        return albumService.findByArtistId(id, pageable);
    }

    @PostMapping
    public ResponseEntity<ArtistResponse> create(@Valid @RequestBody ArtistRequest request) {
        ArtistResponse created = artistService.create(request);
        return ResponseEntity.created(URI.create("/api/artists/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public ArtistResponse update(@PathVariable Long id, @Valid @RequestBody ArtistRequest request) {
        return artistService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        artistService.delete(id);
    }
}
