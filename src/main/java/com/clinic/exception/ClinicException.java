package com.clinic.exception;

/**
 * Base runtime exception for domain and application errors in the clinic system.
 */
public class ClinicException extends RuntimeException {

  public ClinicException(String message) {
    super(message);
  }

  public ClinicException(String message, Throwable cause) {
    super(message, cause);
  }
}
