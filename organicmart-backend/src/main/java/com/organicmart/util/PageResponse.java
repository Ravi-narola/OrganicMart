package com.organicmart.util;

import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Paginated response envelope for list endpoints.
 *
 * <p>Wraps Spring Data's {@link Page} into a stable, versioned API contract
 * so the client isn't coupled to Spring's internal Page structure.
 *
 * <p>Shape:
 * <pre>
 * {
 *   "content": [ ... ],
 *   "page": 0,
 *   "size": 20,
 *   "totalElements": 150,
 *   "totalPages": 8,
 *   "first": true,
 *   "last": false
 * }
 * </pre>
 *
 * @param <T> type of the response content items
 */
@Getter
@Builder
public class PageResponse<T> {

    private final List<T> content;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;
    private final boolean first;
    private final boolean last;

    /**
     * Constructs a {@link PageResponse} from a Spring Data {@link Page}.
     *
     * @param page Spring Data page result
     * @param <T>  content type
     * @return wrapped page response
     */
    public static <T> PageResponse<T> from(Page<T> page) {
        return PageResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}