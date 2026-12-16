package com.discograph.release.controller;

import com.discograph.release.dto.ReleaseRequest;
import com.discograph.release.dto.ReleaseResponse;
import com.discograph.release.service.ReleaseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ReleaseController {

    private final ReleaseService service;

    public ReleaseController(ReleaseService service) {
        this.service = service;
    }

    @GetMapping("/albums/{albumId}/releases")
    public List<ReleaseResponse> findByAlbum(@PathVariable Long albumId) {
        return service.findByAlbumId(albumId);
    }

    @PostMapping("/albums/{albumId}/releases")
    public ResponseEntity<ReleaseResponse> create(@PathVariable Long albumId,
                                                  @Valid @RequestBody ReleaseRequest request) {
        ReleaseResponse created = service.create(albumId, request);
        return ResponseEntity.created(URI.create("/api/releases/" + created.id())).body(created);
    }

    @GetMapping("/releases/{id}")
    public ReleaseResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/releases/{id}")
    public ReleaseResponse update(@PathVariable Long id, @Valid @RequestBody ReleaseRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/releases/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
