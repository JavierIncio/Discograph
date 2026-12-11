package com.discograph.artist.service;

import com.discograph.artist.dto.ArtistRequest;
import com.discograph.artist.dto.ArtistResponse;
import com.discograph.artist.dto.ArtistSummary;
import com.discograph.artist.model.Artist;
import com.discograph.artist.model.ArtistType;
import com.discograph.artist.repository.ArtistRepository;
import com.discograph.shared.exception.BadRequestException;
import com.discograph.shared.exception.ConflictException;
import com.discograph.shared.exception.ResourceNotFoundException;
import com.discograph.shared.web.PageRequests;
import com.discograph.shared.web.PageResponse;
import jakarta.persistence.criteria.Predicate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class ArtistService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("name", "sortName", "beginDate");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.asc("name"));

    private final ArtistRepository repository;

    public ArtistService(ArtistRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ArtistSummary> findAll(String search, ArtistType artistType, Pageable pageable) {
        Pageable validated = PageRequests.of(pageable, SORTABLE_FIELDS, DEFAULT_SORT);
        Page<Artist> result = repository.findAll(filter(search, artistType), validated);
        return PageResponse.from(result, this::toSummary);
    }

    @Transactional(readOnly = true)
    public ArtistResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public ArtistResponse create(ArtistRequest request) {
        Artist artist = new Artist(request.name());
        apply(artist, request);
        return toResponse(repository.save(artist));
    }

    @Transactional
    public ArtistResponse update(Long id, ArtistRequest request) {
        Artist artist = findEntity(id);
        apply(artist, request);
        return toResponse(artist);
    }

    @Transactional
    public void delete(Long id) {
        Artist artist = findEntity(id);
        try {
            repository.delete(artist);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Artist " + id + " is referenced by albums or tracks");
        }
    }

    private Artist findEntity(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Artist not found: " + id));
    }

    private void apply(Artist artist, ArtistRequest request) {
        if (request.beginDate() != null && request.endDate() != null
            && request.endDate().isBefore(request.beginDate())) {
            throw new BadRequestException("'endDate' must be greater than or equal to 'beginDate'");
        }
        artist.setName(request.name().trim());
        artist.setSortName(trimToNull(request.sortName()));
        artist.setArtistType(request.artistType() == null ? ArtistType.OTHER : request.artistType());
        artist.setBeginDate(request.beginDate());
        artist.setEndDate(request.endDate());
        artist.setCountryCode(request.countryCode() == null
            ? null
            : request.countryCode().toUpperCase(Locale.ROOT));
        artist.setBiography(request.biography());
        artist.setImageUrl(request.imageUrl());
        artist.setExternalIds(copyOf(request.externalIds()));
    }

    private Specification<Artist> filter(String search, ArtistType artistType) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("sortName")), pattern)));
            }
            if (artistType != null) {
                predicates.add(cb.equal(root.get("artistType"), artistType));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private ArtistSummary toSummary(Artist artist) {
        return new ArtistSummary(
            artist.getId(), artist.getName(), artist.getSortName(), artist.getArtistType(),
            artist.getBeginDate(), artist.getEndDate(), artist.getCountryCode());
    }

    private ArtistResponse toResponse(Artist artist) {
        return new ArtistResponse(
            artist.getId(), artist.getName(), artist.getSortName(), artist.getArtistType(),
            artist.getBeginDate(), artist.getEndDate(), artist.getCountryCode(),
            artist.getBiography(), artist.getImageUrl(),
            copyOf(artist.getExternalIds()));
    }

    private static Map<String, String> copyOf(Map<String, String> values) {
        return values == null ? Map.of() : new LinkedHashMap<>(values);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
