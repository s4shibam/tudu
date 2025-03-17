package com.s4shibam.tudu.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Pagination metadata returned alongside list responses.
 */
@Getter
@Builder
@AllArgsConstructor
public class PaginationResponse {
  private final int page;
  private final int size;
  private final long totalElements;
  private final int totalPages;
  private final boolean hasNext;
  private final boolean hasPrevious;

  public static PaginationResponse from(PagedResponse<?> pagedResponse) {
    return PaginationResponse.builder()
        .page(pagedResponse.getPage())
        .size(pagedResponse.getSize())
        .totalElements(pagedResponse.getTotalElements())
        .totalPages(pagedResponse.getTotalPages())
        .hasNext(pagedResponse.isHasNext())
        .hasPrevious(pagedResponse.isHasPrevious())
        .build();
  }
}
