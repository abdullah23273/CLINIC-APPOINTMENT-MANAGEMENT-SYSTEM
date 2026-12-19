package com.clinic.service;

import com.clinic.exception.EntityNotFoundException;
import com.clinic.model.Patient;
import com.clinic.pattern.DashboardNotifier;
import com.clinic.repository.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Business service for managing patients and searching patient records.
 */
public class PatientService {

  private static final Logger LOG = LoggerFactory.getLogger(PatientService.class);

  private final Repository<Patient, String> patientRepo;
  private final DashboardNotifier notifier;

  public PatientService(Repository<Patient, String> patientRepo, DashboardNotifier notifier) {
    this.patientRepo = patientRepo;
    this.notifier = notifier;
  }

  /**
   * Validates and creates or updates a patient record.
   */
  public Patient savePatient(
      String id,
      String fullName,
      String phone,
      String email,
      LocalDate dateOfBirth,
      String notes) {
    String cleanName = InputValidator.requireNonBlank(fullName, "Patient name");
    String cleanPhone = InputValidator.requireValidPhone(phone);
    String cleanEmail = InputValidator.requireValidEmail(email);
    LocalDate validDob = InputValidator.requireValidBirthDate(dateOfBirth, LocalDate.now());
    String resolvedId = resolveId(id);
    String cleanNotes = notes == null ? "" : notes.trim();

    Patient patient = new Patient(
        resolvedId, cleanName, cleanPhone, cleanEmail, validDob, cleanNotes);
    patientRepo.save(patient);
    LOG.info("Saved patient {} ({})", patient.getFullName(), patient.getId());
    notifier.notifyObservers();
    return patient;
  }

  public List<Patient> getAllPatients() {
    return patientRepo.findAll();
  }

  /**
   * Finds a patient by ID or throws EntityNotFoundException.
   */
  public Patient getPatientById(String id) {
    return patientRepo.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Patient not found: " + id));
  }

  /**
   * Searches patients by ID, name, phone, or email (case-insensitive).
   */
  public List<Patient> searchPatients(String query) {
    if (query == null || query.trim().isEmpty()) {
      return getAllPatients();
    }
    String needle = query.trim().toLowerCase(Locale.ROOT);
    return getAllPatients().stream()
        .filter(p -> matches(p, needle))
        .toList();
  }

  /**
   * Deletes a patient by ID, throwing if not found.
   */
  public void deletePatient(String id) {
    if (!patientRepo.deleteById(id)) {
      throw new EntityNotFoundException("Patient not found: " + id);
    }
    LOG.info("Deleted patient {}", id);
    notifier.notifyObservers();
  }

  private boolean matches(Patient patient, String needle) {
    return contains(patient.getId(), needle)
        || contains(patient.getFullName(), needle)
        || contains(patient.getPhone(), needle)
        || contains(patient.getEmail(), needle);
  }

  private boolean contains(String field, String needle) {
    return field != null && field.toLowerCase(Locale.ROOT).contains(needle);
  }

  private String resolveId(String id) {
    if (id != null && !id.trim().isEmpty()) {
      return id.trim();
    }
    return "PAT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
  }
}
