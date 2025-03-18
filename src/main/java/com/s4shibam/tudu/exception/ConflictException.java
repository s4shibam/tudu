package com.s4shibam.tudu.exception;

/**
 * Raised for conflicts like duplicate email addresses.
 */
public class ConflictException extends RuntimeException {
  public ConflictException(String message) {
    super(message);
  }
}
