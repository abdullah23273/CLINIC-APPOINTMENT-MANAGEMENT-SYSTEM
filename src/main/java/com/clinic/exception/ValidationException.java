package com.clinic.exception;

/**
 * Thrown when user input or domain data fails validation rules.
 */
public class ValidationException extends ClinicException {

  public ValidationException(String message) {
    super(message);
  }
}
