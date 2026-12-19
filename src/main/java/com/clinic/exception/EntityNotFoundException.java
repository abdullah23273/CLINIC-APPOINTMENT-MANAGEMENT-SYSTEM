package com.clinic.exception;

/**
 * Thrown when a requested patient, doctor, or appointment cannot be found.
 */
public class EntityNotFoundException extends ClinicException {

  public EntityNotFoundException(String message) {
    super(message);
  }
}
