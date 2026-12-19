package com.clinic.service;

import com.clinic.exception.EntityNotFoundException;
import com.clinic.exception.SchedulingConflictException;
import com.clinic.exception.ValidationException;
import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.AppointmentType;
import com.clinic.model.Doctor;
import com.clinic.model.Patient;
import com.clinic.pattern.DashboardNotifier;
import com.clinic.pattern.FeeCalculationStrategy;
import com.clinic.pattern.FeeStrategyFactory;
import com.clinic.repository.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Core service managing appointment booking, double-booking prevention, edits, and statuses.
 */
public class AppointmentService {

  private static final Logger LOG = LoggerFactory.getLogger(AppointmentService.class);

  private final Repository<Appointment, String> appointmentRepo;
  private final Repository<Patient, String> patientRepo;
  private final Repository<Doctor, String> doctorRepo;
  private final DashboardNotifier notifier;

  public AppointmentService(
      Repository<Appointment, String> appointmentRepo,
      Repository<Patient, String> patientRepo,
      Repository<Doctor, String> doctorRepo,
      DashboardNotifier notifier) {
    this.appointmentRepo = appointmentRepo;
    this.patientRepo = patientRepo;
    this.doctorRepo = doctorRepo;
    this.notifier = notifier;
  }

  /**
   * Books a new appointment after validating existence, doctor availability, and conflicts.
   */
  public Appointment bookAppointment(
      String patientId,
      String doctorId,
      LocalDate date,
      LocalTime startTime,
      LocalTime endTime,
      AppointmentType type,
      String notes) {
    Patient patient = requirePatient(patientId);
    Doctor doctor = requireDoctor(doctorId);
    validateTimeWindow(date, startTime, endTime);
    ensureDoctorAvailable(doctor, date, startTime, endTime);
    ensureNoOverlap(doctorId, date, startTime, endTime, null);

    AppointmentType resolvedType = type == null ? AppointmentType.REGULAR : type;
    FeeCalculationStrategy strategy = FeeStrategyFactory.resolve(resolvedType, patient, date);
    double fee = strategy.calculateFee(doctor.getConsultationFee());
    String id = "APT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);

    Appointment appointment = new Appointment(
        id, patientId, doctorId, date, startTime, endTime,
        resolvedType, AppointmentStatus.PENDING, fee, strategy.getDescription(),
        notes == null ? "" : notes.trim());
    appointmentRepo.save(appointment);
    LOG.info("Booked appointment {} for patient {} with doctor {} on {} at {}",
        id, patientId, doctorId, date, startTime);
    notifier.notifyObservers();
    return appointment;
  }

  /**
   * Edits a pending appointment's schedule, type, or notes while re-checking conflicts and fee.
   */
  public Appointment updateAppointment(
      String appointmentId,
      LocalDate date,
      LocalTime startTime,
      LocalTime endTime,
      AppointmentType type,
      String notes) {
    Appointment existing = getAppointmentById(appointmentId);
    if (existing.getStatus() != AppointmentStatus.PENDING) {
      throw new ValidationException("Only PENDING appointments can be edited.");
    }
    Patient patient = requirePatient(existing.getPatientId());
    Doctor doctor = requireDoctor(existing.getDoctorId());
    validateTimeWindow(date, startTime, endTime);
    ensureDoctorAvailable(doctor, date, startTime, endTime);
    ensureNoOverlap(existing.getDoctorId(), date, startTime, endTime, appointmentId);

    AppointmentType resolvedType = type == null ? AppointmentType.REGULAR : type;
    FeeCalculationStrategy strategy = FeeStrategyFactory.resolve(resolvedType, patient, date);

    existing.setDate(date);
    existing.setStartTime(startTime);
    existing.setEndTime(endTime);
    existing.setType(resolvedType);
    existing.setFeeCharged(strategy.calculateFee(doctor.getConsultationFee()));
    existing.setDiscountApplied(strategy.getDescription());
    existing.setNotes(notes == null ? "" : notes.trim());

    appointmentRepo.save(existing);
    LOG.info("Updated appointment {}", appointmentId);
    notifier.notifyObservers();
    return existing;
  }

  /**
   * Transitions an appointment status according to clinic lifecycle rules.
   */
  public Appointment updateStatus(String appointmentId, AppointmentStatus newStatus) {
    if (newStatus == null) {
      throw new ValidationException("Appointment status is required.");
    }
    Appointment existing = getAppointmentById(appointmentId);
    validateStatusTransition(existing.getStatus(), newStatus);
    existing.setStatus(newStatus);
    appointmentRepo.save(existing);
    LOG.info("Updated appointment {} status to {}", appointmentId, newStatus);
    notifier.notifyObservers();
    return existing;
  }

  public List<Appointment> getAllAppointments() {
    return appointmentRepo.findAll();
  }

  /**
   * Retrieves an appointment by ID or throws EntityNotFoundException.
   */
  public Appointment getAppointmentById(String id) {
    return appointmentRepo.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Appointment not found: " + id));
  }

  /**
   * Filters appointments by optional search text, date, and status.
   */
  public List<Appointment> searchAppointments(
      String query,
      LocalDate dateFilter,
      AppointmentStatus statusFilter) {
    String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
    return getAllAppointments().stream()
        .filter(a -> dateFilter == null || dateFilter.equals(a.getDate()))
        .filter(a -> statusFilter == null || statusFilter == a.getStatus())
        .filter(a -> needle.isEmpty() || matchesText(a, needle))
        .toList();
  }

  /**
   * Previews the calculated fee strategy for a patient, doctor, type, and date.
   */
  public FeeCalculationStrategy previewFeeStrategy(
      String patientId,
      AppointmentType type,
      LocalDate date) {
    Patient patient = requirePatient(patientId);
    LocalDate refDate = date == null ? LocalDate.now() : date;
    return FeeStrategyFactory.resolve(type, patient, refDate);
  }

  private boolean matchesText(Appointment appointment, String needle) {
    if (contains(appointment.getId(), needle)
        || contains(appointment.getPatientId(), needle)
        || contains(appointment.getDoctorId(), needle)) {
      return true;
    }
    String patientName = patientRepo.findById(appointment.getPatientId())
        .map(Patient::getFullName).orElse("");
    String doctorName = doctorRepo.findById(appointment.getDoctorId())
        .map(Doctor::getFullName).orElse("");
    return contains(patientName, needle) || contains(doctorName, needle);
  }

  private boolean contains(String field, String needle) {
    return field != null && field.toLowerCase(Locale.ROOT).contains(needle);
  }

  private Patient requirePatient(String patientId) {
    return patientRepo.findById(patientId)
        .orElseThrow(() -> new EntityNotFoundException("Patient not found: " + patientId));
  }

  private Doctor requireDoctor(String doctorId) {
    return doctorRepo.findById(doctorId)
        .orElseThrow(() -> new EntityNotFoundException("Doctor not found: " + doctorId));
  }

  private void validateTimeWindow(LocalDate date, LocalTime startTime, LocalTime endTime) {
    if (date == null || startTime == null || endTime == null) {
      throw new ValidationException("Appointment date, start time, and end time are required.");
    }
    if (!startTime.isBefore(endTime)) {
      throw new ValidationException("Appointment start time must be before end time.");
    }
  }

  private void ensureDoctorAvailable(
      Doctor doctor,
      LocalDate date,
      LocalTime startTime,
      LocalTime endTime) {
    if (!doctor.getAvailability().isAvailableOn(date.getDayOfWeek(), startTime, endTime)) {
      throw new SchedulingConflictException(
          "Doctor " + doctor.getFullName() + " is not available on "
              + date.getDayOfWeek() + " between " + startTime + " and " + endTime + ".");
    }
  }

  private void ensureNoOverlap(
      String doctorId,
      LocalDate date,
      LocalTime startTime,
      LocalTime endTime,
      String excludeAppointmentId) {
    boolean conflict = appointmentRepo.findAll().stream()
        .filter(a -> !a.getId().equals(excludeAppointmentId))
        .filter(a -> doctorId.equals(a.getDoctorId()) && date.equals(a.getDate()))
        .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
        .anyMatch(a -> startTime.isBefore(a.getEndTime()) && a.getStartTime().isBefore(endTime));
    if (conflict) {
      throw new SchedulingConflictException(
          "Double-booking prevented: doctor already has an active appointment in that time slot.");
    }
  }

  private void validateStatusTransition(AppointmentStatus current, AppointmentStatus next) {
    if (current == next) {
      return;
    }
    if (current == AppointmentStatus.COMPLETED || current == AppointmentStatus.CANCELLED) {
      throw new ValidationException(
          "Cannot change status of a " + current + " appointment.");
    }
    if (current == AppointmentStatus.MISSED && next != AppointmentStatus.CANCELLED) {
      throw new ValidationException(
          "A MISSED appointment can only be changed to CANCELLED.");
    }
  }
}
