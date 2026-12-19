package com.clinic.service;

import com.clinic.model.Patient;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Extracted class responsible for parsing a single CSV line into a Patient domain object.
 */
public class CsvPatientRowParser {

  private static final LocalDate DEFAULT_DOB = LocalDate.of(1990, 1, 1);
  private final CsvImportOptions options;
  private final PatientNoteDecorator noteDecorator;

  public CsvPatientRowParser(CsvImportOptions options) {
    this.options = options;
    this.noteDecorator = PatientNoteDecorator.forOption(options.appendSeniorNote());
  }

  /**
   * Parses a CSV row into a Patient if it contains required ID and name fields.
   */
  public Optional<Patient> parse(String line) {
    if (line == null || line.trim().isEmpty()) {
      return Optional.empty();
    }
    String[] parts = line.split(",", -1);
    if (parts.length < 4) {
      return Optional.empty();
    }
    String id = readField(parts, 0);
    String name = readField(parts, 1);
    if (id.isEmpty() || name.isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(buildPatient(parts, id, name));
  }

  private Patient buildPatient(String[] parts, String id, String name) {
    String phone = withFallback(readField(parts, 2), options.fallbackPhone());
    String email = withFallback(readField(parts, 3), options.fallbackEmail());
    LocalDate dob = parseDate(parts);
    String baseNote = parts.length > 5 ? parts[5].trim() : "";
    Patient patient = new Patient(id, name, phone, email, dob, baseNote);
    patient.setNotes(noteDecorator.decorate(baseNote, patient, options.referenceDate()));
    return patient;
  }

  private String readField(String[] parts, int index) {
    String raw = parts[index];
    return options.trimFields() ? raw.trim() : raw;
  }

  private String withFallback(String value, String fallback) {
    return value.isEmpty() ? fallback : value;
  }

  private LocalDate parseDate(String[] parts) {
    if (parts.length > 4 && !parts[4].trim().isEmpty()) {
      return LocalDate.parse(parts[4].trim());
    }
    return DEFAULT_DOB;
  }
}
