package com.s4shibam.tudu.exception;

/**
 * Raised when a requested resource does not exist for the current user.
 */
public class ResourceNotFoundException extends RuntimeException {
  public ResourceNotFoundException(String message) {
    super(message);
  }
}
