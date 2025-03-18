package com.s4shibam.tudu.exception;

/**
 * Thrown when authentication credentials are absent or invalid outside of
 * Spring Security's standard filter chain.
 */
public class UnauthorizedException extends RuntimeException {
  public UnauthorizedException(String message) {
    super(message);
  }
}
