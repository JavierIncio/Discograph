package com.discograph.label.service;

import com.discograph.label.dto.LabelRequest;
import com.discograph.label.dto.LabelResponse;
import com.discograph.label.model.Label;
import com.discograph.label.repository.LabelRepository;
import com.discograph.shared.exception.ResourceNotFoundException;
import com.discograph.shared.web.PageRequests;
import com.discograph.shared.web.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
public class LabelService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("name");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.asc("name"));

    private final LabelRepository repository;

    public LabelService(LabelRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageResponse<LabelResponse> findAll(String search, Pageable pageable) {
        Pageable validated = PageRequests.of(pageable, SORTABLE_FIELDS, DEFAULT_SORT);
        Page<Label> result = repository.findAll(filter(search), validated);
        return PageResponse.from(result, this::toResponse);
    }

    @Transactional(readOnly = true)
    public LabelResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public LabelResponse create(LabelRequest request) {
        Label label = new Label(request.name().trim());
        apply(label, request);
        return toResponse(repository.save(label));
    }

    @Transactional
    public LabelResponse update(Long id, LabelRequest request) {
        Label label = findEntity(id);
        apply(label, request);
        return toResponse(label);
    }

    @Transactional
    public void delete(Long id) {
        Label label = findEntity(id);
        repository.delete(label);
    }

    private Label findEntity(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Label not found: " + id));
    }

    private void apply(Label label, LabelRequest request) {
        label.setName(request.name().trim());
        label.setCountryCode(request.countryCode() == null
            ? null
            : request.countryCode().toUpperCase(Locale.ROOT));
        label.setWebsite(request.website());
        label.setDescription(request.description());
    }

    private Specification<Label> filter(String search) {
        return (root, query, cb) -> {
            if (search == null || search.isBlank()) {
                return cb.conjunction();
            }
            String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
            return cb.like(cb.lower(root.get("name")), pattern);
        };
    }

    private LabelResponse toResponse(Label label) {
        return new LabelResponse(
            label.getId(), label.getName(), label.getCountryCode(),
            label.getWebsite(), label.getDescription());
    }
}
