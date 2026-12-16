package com.discograph.release.service;

import com.discograph.album.model.Album;
import com.discograph.album.repository.AlbumRepository;
import com.discograph.label.model.Label;
import com.discograph.label.repository.LabelRepository;
import com.discograph.release.dto.ReleaseRequest;
import com.discograph.release.dto.ReleaseResponse;
import com.discograph.release.model.Release;
import com.discograph.release.repository.ReleaseRepository;
import com.discograph.shared.exception.BadRequestException;
import com.discograph.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class ReleaseService {

    private final ReleaseRepository releaseRepository;
    private final AlbumRepository albumRepository;
    private final LabelRepository labelRepository;

    public ReleaseService(ReleaseRepository releaseRepository, AlbumRepository albumRepository,
                          LabelRepository labelRepository) {
        this.releaseRepository = releaseRepository;
        this.albumRepository = albumRepository;
        this.labelRepository = labelRepository;
    }

    @Transactional(readOnly = true)
    public List<ReleaseResponse> findByAlbumId(Long albumId) {
        findAlbum(albumId);
        return releaseRepository.findByAlbumIdOrderByReleaseDateAsc(albumId).stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public ReleaseResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public ReleaseResponse create(Long albumId, ReleaseRequest request) {
        Album album = findAlbum(albumId);
        Release release = new Release(album);
        apply(release, request);
        return toResponse(releaseRepository.save(release));
    }

    @Transactional
    public ReleaseResponse update(Long id, ReleaseRequest request) {
        Release release = findEntity(id);
        apply(release, request);
        return toResponse(release);
    }

    @Transactional
    public void delete(Long id) {
        Release release = findEntity(id);
        releaseRepository.delete(release);
    }

    private Album findAlbum(Long albumId) {
        return albumRepository.findById(albumId)
            .orElseThrow(() -> new ResourceNotFoundException("Album not found: " + albumId));
    }

    private Release findEntity(Long id) {
        return releaseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Release not found: " + id));
    }

    private void apply(Release release, ReleaseRequest request) {
        release.setReleaseDate(request.releaseDate());
        release.setCountryCode(request.countryCode() == null
            ? null
            : request.countryCode().toUpperCase(Locale.ROOT));
        release.setFormat(request.format());
        release.setEditionDescription(request.editionDescription());
        release.setCatalogNumber(request.catalogNumber());
        release.setBarcode(request.barcode());
        release.setMediaCount(request.mediaCount());
        release.setNotes(request.notes());
        release.setExternalReleaseId(request.externalReleaseId());
        release.setLabel(resolveLabel(request.labelId()));
    }

    private Label resolveLabel(Long labelId) {
        if (labelId == null) {
            return null;
        }
        return labelRepository.findById(labelId)
            .orElseThrow(() -> new BadRequestException("Label not found: " + labelId));
    }

    private ReleaseResponse toResponse(Release release) {
        Label label = release.getLabel();
        return new ReleaseResponse(
            release.getId(),
            release.getAlbum().getId(),
            release.getReleaseDate(),
            release.getCountryCode(),
            release.getFormat(),
            release.getEditionDescription(),
            release.getCatalogNumber(),
            release.getBarcode(),
            label == null ? null : label.getId(),
            label == null ? null : label.getName(),
            release.getMediaCount(),
            release.getNotes(),
            release.getExternalReleaseId());
    }
}
