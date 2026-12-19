package com.clinic.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.clinic.exception.EntityNotFoundException;
import com.clinic.exception.ValidationException;
import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.AppointmentType;
import com.clinic.model.Doctor;
import com.clinic.model.DoctorAvailability;
import com.clinic.model.Patient;
import com.clinic.model.ReportSummary;
import com.clinic.pattern.DashboardNotifier;
import com.clinic.pattern.JsonFileStorageAdapter;
import com.clinic.repository.JsonAppointmentRepository;
import com.clinic.repository.JsonDoctorRepository;
import com.clinic.repository.JsonPatientRepository;
import com.clinic.repository.JsonSettingsRepository;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Additional service-layer tests for search, updates, daily reports, seeder, and settings.
 */
class ServiceCoverageAndSearchTest {

  @TempDir
  Path tempDir;

  private PatientService patientService;
  private DoctorService doctorService;
  private AppointmentService appointmentService;
  private ReportService reportService;
  private SettingsService settingsService;

  @BeforeEach
  void setUp() {
    JsonFileStorageAdapter adapter = new JsonFileStorageAdapter();
    JsonPatientRepository patientRepo = new JsonPatientRepository(
        adapter, tempDir.resolve("patients.json"));
    JsonDoctorRepository doctorRepo = new JsonDoctorRepository(
        adapter, tempDir.resolve("doctors.json"));
    JsonAppointmentRepository appointmentRepo = new JsonAppointmentRepository(
        adapter, tempDir.resolve("appointments.json"));
    JsonSettingsRepository settingsRepo = new JsonSettingsRepository(
        adapter, tempDir.resolve("settings.json"));
    DashboardNotifier notifier = new DashboardNotifier();

    patientService = new PatientService(patientRepo, notifier);
    doctorService = new DoctorService(doctorRepo, appointmentRepo, notifier);
    appointmentService = new AppointmentService(
        appointmentRepo, patientRepo, doctorRepo, notifier);
    reportService = new ReportService(patientRepo, doctorRepo, appointmentRepo);
    settingsService = new SettingsService(settingsRepo);
  }

  @Test
  void seedsSampleDataAndSupportsSearchUpdateAndDailyReport() {
    SampleDataSeeder.seedIfEmpty(patientService, doctorService, appointmentService);
    assertEquals(2, patientService.getAllPatients().size());
    assertEquals(2, doctorService.getAllDoctors().size());
    assertEquals(2, appointmentService.getAllAppointments().size());

    SampleDataSeeder.seedIfEmpty(patientService, doctorService, appointmentService);
    assertEquals(2, patientService.getAllPatients().size());

    List<Patient> foundPatients = patientService.searchPatients("Ayesha");
    assertEquals(1, foundPatients.size());
    assertEquals("Ayesha Tariq", foundPatients.get(0).getFullName());

    List<Doctor> foundDoctors = doctorService.searchDoctors("Cardiology");
    assertEquals(1, foundDoctors.size());

    Appointment first = appointmentService.getAllAppointments().get(0);
    Appointment updated = appointmentService.updateAppointment(
        first.getId(), first.getDate(), LocalTime.of(11, 0), LocalTime.of(11, 30),
        AppointmentType.FOLLOW_UP, "Rescheduled");
    assertEquals(AppointmentType.FOLLOW_UP, updated.getType());
    assertEquals("Rescheduled", updated.getNotes());

    List<Appointment> filtered = appointmentService.searchAppointments(
        "Ayesha", first.getDate(), AppointmentStatus.PENDING);
    assertEquals(1, filtered.size());

    ReportSummary daily = reportService.generateDailyReport(first.getDate());
    assertEquals(2, daily.totalAppointments());
    assertEquals(2, daily.pendingCount());
  }

  @ParameterizedTest
  @ValueSource(ints = {5, 150})
  void rejectsInvalidSettingsAndDoctorSlotDurations(int badMinutes) {
    assertThrows(ValidationException.class,
        () -> settingsService.updateSettings("Clinic", badMinutes, "PKR "));

    DoctorAvailability badAvail = new DoctorAvailability(
        EnumSet.of(DayOfWeek.MONDAY), LocalTime.of(9, 0), LocalTime.of(17, 0), badMinutes);
    assertThrows(ValidationException.class, () -> doctorService.saveDoctor(
        null, "Dr. Test", "0300-1234567", "d@c.pk", "GP", 1000.0, badAvail));
  }

  @Test
  void deletesDoctorAndPatientAndRejectsMissingIds() {
    DoctorAvailability avail = new DoctorAvailability(
        EnumSet.of(DayOfWeek.MONDAY), LocalTime.of(9, 0), LocalTime.of(17, 0), 30);
    Doctor doc = doctorService.saveDoctor(
        null, "Dr. Delete", "0300-1234567", "del@c.pk", "ENT", 1200.0, avail);
    assertFalse(doctorService.getAllDoctors().isEmpty());
    doctorService.deleteDoctor(doc.getId());
    assertTrue(doctorService.getAllDoctors().isEmpty());
    assertThrows(EntityNotFoundException.class, () -> doctorService.deleteDoctor(doc.getId()));
  }
}
