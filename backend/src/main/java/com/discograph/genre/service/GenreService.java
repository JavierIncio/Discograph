package com.discograph.genre.service;

import com.discograph.genre.dto.GenreRequest;
import com.discograph.genre.dto.GenreResponse;
import com.discograph.genre.model.Genre;
import com.discograph.genre.repository.GenreRepository;
import com.discograph.shared.exception.BadRequestException;
import com.discograph.shared.exception.ConflictException;
import com.discograph.shared.exception.ResourceNotFoundException;
import com.discograph.shared.web.PageRequests;
import com.discograph.shared.web.PageResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
public class GenreService {
    private static final Set<String> SORTABLE_FIELDS = Set.of("name");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.asc("name"));

    private final GenreRepository repository;

    public GenreService(GenreRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageResponse<GenreResponse> findAll(String search, Pageable pageable) {
        Pageable validated = PageRequests.of(pageable, SORTABLE_FIELDS, DEFAULT_SORT);
        Page<Genre> result = repository.findAll(filter(search), validated);
        return PageResponse.from(result, this::toResponse);
    }

    @Transactional(readOnly = true)
    public GenreResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public GenreResponse create(GenreRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name))
            throw new ConflictException("Genre name already exists: " + name);

        Genre genre = new Genre(name);
        apply(genre, request);

        try {
            return toResponse(repository.saveAndFlush(genre));
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Genre name already exists: " + name);
        }
    }

    @Transactional
    public GenreResponse update(Long id, GenreRequest request) {
        Genre genre = findEntity(id);
        String name = request.name().trim();

        if (repository.existsByNameIgnoreCaseAndIdNot(name, id))
            throw new ConflictException("Genre name already exists: " + name);

        try {
            apply(genre, request);
            return toResponse(repository.saveAndFlush(genre));
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Genre name already exists: " + name);
        }
    }

    @Transactional
    public void delete(Long id) {
        Genre genre = findEntity(id);
        try {
            repository.delete(genre);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Genre " + id + " is referenced by albums");
        }
    }

    private Genre findEntity(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Genre not found: " + id));
    }

    private void apply(Genre genre, GenreRequest request) {
        genre.setName(request.name().trim());
        genre.setDescription(request.description());

        if (request.parentGenreId() == null) {
            genre.setParentGenre(null);
            return;
        }

        if (genre.getId() != null && genre.getId().equals(request.parentGenreId()))
            throw new BadRequestException("Genre cannot be its own parent");

        Genre parent = repository.findById(request.parentGenreId())
            .orElseThrow(() -> new BadRequestException("Parent genre not found: " + request.parentGenreId()));

        genre.setParentGenre(parent);
    }

    private Specification<Genre> filter(String search) {
        return (root, query, cb) -> {
            if (search == null || search.isBlank())
                return cb.conjunction();
            String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
            return cb.like(cb.lower(root.get("name")), pattern);
        };
    }

    private GenreResponse toResponse(Genre genre) {
        Long parentGenreId = genre.getParentGenre() == null ? null : genre.getParentGenre().getId();
        return new GenreResponse(genre.getId(), genre.getName(), genre.getDescription(), parentGenreId);
    }
}
