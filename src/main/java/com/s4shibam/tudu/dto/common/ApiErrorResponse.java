package com.s4shibam.tudu.dto.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Minimal error response shape used across the API.
 */
@Getter
@AllArgsConstructor
public class ApiErrorResponse {
  private final String message;
  private final int status;
}
