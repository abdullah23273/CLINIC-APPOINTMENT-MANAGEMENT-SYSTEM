package com.clinic.service;

import com.clinic.exception.EntityNotFoundException;
import com.clinic.exception.ValidationException;
import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.Doctor;
import com.clinic.model.DoctorAvailability;
import com.clinic.pattern.DashboardNotifier;
import com.clinic.repository.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Business service for managing doctors, availability schedules, and open slots.
 */
public class DoctorService {

  private static final Logger LOG = LoggerFactory.getLogger(DoctorService.class);

  private final Repository<Doctor, String> doctorRepo;
  private final Repository<Appointment, String> appointmentRepo;
  private final DashboardNotifier notifier;

  public DoctorService(
      Repository<Doctor, String> doctorRepo,
      Repository<Appointment, String> appointmentRepo,
      DashboardNotifier notifier) {
    this.doctorRepo = doctorRepo;
    this.appointmentRepo = appointmentRepo;
    this.notifier = notifier;
  }

  /**
   * Validates and creates or updates a doctor and their availability schedule.
   */
  public Doctor saveDoctor(
      String id,
      String fullName,
      String phone,
      String email,
      String specialization,
      double consultationFee,
      DoctorAvailability availability) {
    String cleanName = InputValidator.requireNonBlank(fullName, "Doctor name");
    String cleanPhone = InputValidator.requireValidPhone(phone);
    String cleanEmail = InputValidator.requireValidEmail(email);
    String cleanSpec = InputValidator.requireNonBlank(specialization, "Specialization");
    double validFee = InputValidator.requirePositiveAmount(consultationFee, "Consultation fee");
    validateAvailability(availability);

    String resolvedId = resolveId(id);
    Doctor doctor = new Doctor(
        resolvedId, cleanName, cleanPhone, cleanEmail, cleanSpec, validFee, availability);
    doctorRepo.save(doctor);
    LOG.info("Saved doctor {} ({})", doctor.getFullName(), doctor.getId());
    notifier.notifyObservers();
    return doctor;
  }

  public List<Doctor> getAllDoctors() {
    return doctorRepo.findAll();
  }

  /**
   * Finds a doctor by ID or throws EntityNotFoundException.
   */
  public Doctor getDoctorById(String id) {
    return doctorRepo.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Doctor not found: " + id));
  }

  /**
   * Searches doctors by name, specialization, or ID.
   */
  public List<Doctor> searchDoctors(String query) {
    if (query == null || query.trim().isEmpty()) {
      return getAllDoctors();
    }
    String needle = query.trim().toLowerCase(Locale.ROOT);
    return getAllDoctors().stream()
        .filter(d -> contains(d.getId(), needle)
            || contains(d.getFullName(), needle)
            || contains(d.getSpecialization(), needle))
        .toList();
  }

  /**
   * Deletes a doctor by ID, throwing if not found.
   */
  public void deleteDoctor(String id) {
    if (!doctorRepo.deleteById(id)) {
      throw new EntityNotFoundException("Doctor not found: " + id);
    }
    LOG.info("Deleted doctor {}", id);
    notifier.notifyObservers();
  }

  /**
   * Returns available slot start times for a doctor on a given date, excluding booked slots.
   */
  public List<LocalTime> getAvailableSlots(String doctorId, LocalDate date) {
    Doctor doctor = getDoctorById(doctorId);
    DoctorAvailability availability = doctor.getAvailability();
    if (date == null || !availability.getWorkingDays().contains(date.getDayOfWeek())) {
      return List.of();
    }
    int duration = availability.getSlotDurationMinutes();
    List<Appointment> existing = appointmentRepo.findAll().stream()
        .filter(a -> doctorId.equals(a.getDoctorId())
            && date.equals(a.getDate())
            && a.getStatus() != AppointmentStatus.CANCELLED)
        .toList();
    return availability.generateSlots().stream()
        .filter(slot -> isSlotFree(slot, slot.plusMinutes(duration), existing))
        .toList();
  }

  private boolean isSlotFree(
      LocalTime start,
      LocalTime end,
      List<Appointment> bookedAppointments) {
    return bookedAppointments.stream()
        .noneMatch(a -> start.isBefore(a.getEndTime()) && a.getStartTime().isBefore(end));
  }

  private void validateAvailability(DoctorAvailability availability) {
    if (availability == null || availability.getWorkingDays().isEmpty()) {
      throw new ValidationException("At least one working day is required.");
    }
    if (availability.getStartTime() == null || availability.getEndTime() == null
        || !availability.getStartTime().isBefore(availability.getEndTime())) {
      throw new ValidationException("Start time must be before end time.");
    }
    if (availability.getSlotDurationMinutes() < 10 || availability.getSlotDurationMinutes() > 120) {
      throw new ValidationException("Slot duration must be between 10 and 120 minutes.");
    }
  }

  private boolean contains(String field, String needle) {
    return field != null && field.toLowerCase(Locale.ROOT).contains(needle);
  }

  private String resolveId(String id) {
    if (id != null && !id.trim().isEmpty()) {
      return id.trim();
    }
    return "DOC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
  }
}
