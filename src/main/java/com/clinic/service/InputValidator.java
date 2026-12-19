package com.clinic.service;

import com.clinic.exception.ValidationException;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Shared validation utilities for domain services.
 */
public final class InputValidator {

  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
  private static final Pattern PHONE_PATTERN =
      Pattern.compile("^[0-9+\\-()\\s]{7,20}$");

  private InputValidator() {
  }

  /**
   * Ensures a string field is non-null and non-blank.
   */
  public static String requireNonBlank(String value, String fieldName) {
    if (value == null || value.trim().isEmpty()) {
      throw new ValidationException(fieldName + " is required.");
    }
    return value.trim();
  }

  /**
   * Validates email format when provided, or rejects invalid format.
   */
  public static String requireValidEmail(String email) {
    String trimmed = requireNonBlank(email, "Email");
    if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
      throw new ValidationException("Email format is invalid.");
    }
    return trimmed;
  }

  /**
   * Validates phone number length and allowed characters.
   */
  public static String requireValidPhone(String phone) {
    String trimmed = requireNonBlank(phone, "Phone");
    if (!PHONE_PATTERN.matcher(trimmed).matches()) {
      throw new ValidationException("Phone number must be 7-20 valid characters.");
    }
    return trimmed;
  }

  /**
   * Validates that date of birth is present and not in the future.
   */
  public static LocalDate requireValidBirthDate(LocalDate dob, LocalDate today) {
    if (dob == null) {
      throw new ValidationException("Date of birth is required.");
    }
    if (dob.isAfter(today)) {
      throw new ValidationException("Date of birth cannot be in the future.");
    }
    return dob;
  }

  /**
   * Validates that a monetary amount is non-negative.
   */
  public static double requirePositiveAmount(double amount, String fieldName) {
    if (Double.isNaN(amount) || amount <= 0.0) {
      throw new ValidationException(fieldName + " must be greater than zero.");
    }
    return amount;
  }
}
