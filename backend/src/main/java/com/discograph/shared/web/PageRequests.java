package com.discograph.shared.web;

import com.discograph.shared.exception.BadRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class PageRequests {

    public static final int MAX_SIZE = 100;

    private PageRequests() {
    }

    public static Pageable of(Pageable pageable, Set<String> allowedSortFields, Sort defaultSort) {
        if (pageable.isUnpaged() || pageable.getPageSize() < 1 || pageable.getPageSize() > MAX_SIZE) {
            throw new BadRequestException("'size' must be between 1 and " + MAX_SIZE);
        }
        Sort sort = validateSort(pageable.getSort(), allowedSortFields);
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
            sort.isSorted() ? sort : defaultSort);
    }

    private static Sort validateSort(Sort sort, Set<String> allowedSortFields) {
        for (Sort.Order order : sort) {
            if (!allowedSortFields.contains(order.getProperty())) {
                throw new BadRequestException("Invalid sort field: '" + order.getProperty() + "'");
            }
        }
        return sort;
    }
}
