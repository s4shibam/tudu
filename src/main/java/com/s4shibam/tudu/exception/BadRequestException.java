package com.s4shibam.tudu.exception;

/**
 * Raised when the client sends invalid input that is not covered by bean
 * validation alone.
 */
public class BadRequestException extends RuntimeException {
  public BadRequestException(String message) {
    super(message);
  }
}
