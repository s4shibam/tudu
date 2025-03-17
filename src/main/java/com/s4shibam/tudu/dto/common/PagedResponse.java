package com.s4shibam.tudu.dto.common;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Internal pagination envelope returned by the service layer. Exposes only the
 * fields clients need ({@code items}, {@code page}, {@code size},
 * {@code totalElements}, etc.) instead of leaking Spring Data's
 * Spring Data's Page internals into the API contract.
 */
@Getter
@Builder
@AllArgsConstructor
public class PagedResponse<T> {
  private final List<T> items;
  private final int page;
  private final int size;
  private final long totalElements;
  private final int totalPages;
  private final boolean hasNext;
  private final boolean hasPrevious;
}
