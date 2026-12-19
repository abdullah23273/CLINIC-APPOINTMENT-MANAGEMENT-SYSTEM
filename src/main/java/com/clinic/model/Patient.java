package com.clinic.model;

import java.time.LocalDate;
import java.time.Period;

/**
 * Represents a clinic patient with date of birth and senior citizen calculation.
 */
public class Patient extends Person {

  public static final int SENIOR_AGE_THRESHOLD = 60;

  private LocalDate dateOfBirth;
  private String notes;

  public Patient() {
  }

  public Patient(
      String id,
      String fullName,
      String phone,
      String email,
      LocalDate dateOfBirth,
      String notes) {
    super(id, fullName, phone, email);
    this.dateOfBirth = dateOfBirth;
    this.notes = notes;
  }

  public LocalDate getDateOfBirth() {
    return dateOfBirth;
  }

  public void setDateOfBirth(LocalDate dateOfBirth) {
    this.dateOfBirth = dateOfBirth;
  }

  public String getNotes() {
    return notes;
  }

  public void setNotes(String notes) {
    this.notes = notes;
  }

  /**
   * Computes the patient's age in years as of the given reference date.
   */
  public int getAge(LocalDate referenceDate) {
    if (dateOfBirth == null || referenceDate == null || dateOfBirth.isAfter(referenceDate)) {
      return 0;
    }
    return Period.between(dateOfBirth, referenceDate).getYears();
  }

  /**
   * Returns true if the patient is 60 years or older on the reference date.
   */
  public boolean isSeniorCitizen(LocalDate referenceDate) {
    return getAge(referenceDate) >= SENIOR_AGE_THRESHOLD;
  }
}
