package com.s4shibam.tudu.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Standard success response envelope: {@code { message, data, pagination }}.
 */
@Getter
@Builder
@AllArgsConstructor
public class ApiResponse<T> {
  private final String message;
  private final T data;
  private final PaginationResponse pagination;

  public static <T> ApiResponse<T> success(String message, T data) {
    return ApiResponse.<T>builder().message(message).data(data).build();
  }

  public static <T> ApiResponse<T> success(String message, T data, PaginationResponse pagination) {
    return ApiResponse.<T>builder().message(message).data(data).pagination(pagination).build();
  }
}
