package com.clinic.exception;

/**
 * Thrown when an appointment overlaps with an existing booking or outside doctor hours.
 */
public class SchedulingConflictException extends ClinicException {

  public SchedulingConflictException(String message) {
    super(message);
  }
}
