package com.clinic.exception;

/**
 * Thrown when reading or writing persistent JSON or CSV storage fails.
 */
public class StorageException extends ClinicException {

  public StorageException(String message, Throwable cause) {
    super(message, cause);
  }

  public StorageException(String message) {
    super(message);
  }
}
