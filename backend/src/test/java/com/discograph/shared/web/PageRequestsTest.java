package com.discograph.shared.web;

import com.discograph.shared.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

class PageRequestsTest {

    private static final Set<String> ALLOWED = Set.of("name", "sortName", "beginDate");

    @Test
    void appliesDefaultSortWhenRequestIsUnsorted() {
        Pageable pageable = PageRequests.of(PageRequest.of(0, 20), ALLOWED, Sort.by("name"));

        assertThat(pageable.getPageNumber()).isZero();
        assertThat(pageable.getPageSize()).isEqualTo(20);
        assertThat(pageable.getSort().getOrderFor("name")).isNotNull();
        assertThat(pageable.getSort().getOrderFor("name").getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void keepsRequestedSort() {
        Sort sort = Sort.by(
            new Sort.Order(Sort.Direction.DESC, "beginDate"),
            new Sort.Order(Sort.Direction.ASC, "name"));

        Pageable pageable = PageRequests.of(PageRequest.of(1, 50, sort), ALLOWED, Sort.by("name"));

        assertThat(pageable.getPageNumber()).isEqualTo(1);
        assertThat(pageable.getPageSize()).isEqualTo(50);
        assertThat(pageable.getSort().toList())
            .extracting(Sort.Order::getProperty, Sort.Order::getDirection)
            .containsExactly(
                tuple("beginDate", Sort.Direction.DESC),
                tuple("name", Sort.Direction.ASC));
    }

    @Test
    void rejectsUnknownSortField() {
        assertThatThrownBy(() -> PageRequests.of(
            PageRequest.of(0, 20, Sort.by("biography")), ALLOWED, Sort.by("name")))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("biography");
    }

    @Test
    void rejectsTooLargePageSize() {
        assertThatThrownBy(() -> PageRequests.of(PageRequest.of(0, 101), ALLOWED, Sort.by("name")))
            .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> PageRequests.of(PageRequest.of(0, 1000), ALLOWED, Sort.by("name")))
            .isInstanceOf(BadRequestException.class);
    }

    @Test
    void rejectsUnpagedRequest() {
        assertThatThrownBy(() -> PageRequests.of(Pageable.unpaged(), ALLOWED, Sort.by("name")))
            .isInstanceOf(BadRequestException.class);
    }
}
