package com.clinic.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.AppointmentType;
import com.clinic.model.ClinicSettings;
import com.clinic.model.DashboardStats;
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
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.EnumSet;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * End-to-end integration test exercising JSON persistence, services, observer, and reporting.
 */
class ClinicIntegrationTest {

  @TempDir
  Path tempDir;

  @Test
  void endToEndBookingStatusUpdateDashboardAndReportExport() throws IOException {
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
    AtomicInteger notifications = new AtomicInteger();
    notifier.addObserver(notifications::incrementAndGet);

    PatientService patientService = new PatientService(patientRepo, notifier);
    DoctorService doctorService = new DoctorService(doctorRepo, appointmentRepo, notifier);
    AppointmentService appointmentService = new AppointmentService(
        appointmentRepo, patientRepo, doctorRepo, notifier);
    ReportService reportService = new ReportService(patientRepo, doctorRepo, appointmentRepo);
    SettingsService settingsService = new SettingsService(settingsRepo);

    ClinicSettings savedSettings = settingsService.updateSettings("Test Clinic", 30, "PKR ");
    assertEquals("Test Clinic", savedSettings.getClinicName());

    Patient patient = patientService.savePatient(null, "Narmeen Ubaid", "0300-5556677",
        "narmeen@example.com", LocalDate.of(2000, 3, 15), "New");
    DoctorAvailability availability = new DoctorAvailability(
        EnumSet.allOf(DayOfWeek.class), LocalTime.of(9, 0), LocalTime.of(17, 0), 30);
    Doctor doctor = doctorService.saveDoctor(null, "Dr. Abdullah", "0311-2223344",
        "abdullah@clinic.pk", "Dermatology", 2500.0, availability);

    LocalDate today = LocalDate.of(2026, 12, 21);
    Appointment appt = appointmentService.bookAppointment(patient.getId(), doctor.getId(),
        today, LocalTime.of(10, 0), LocalTime.of(10, 30), AppointmentType.REGULAR, "Initial");
    appointmentService.updateStatus(appt.getId(), AppointmentStatus.COMPLETED);

    DashboardStats stats = reportService.getDashboardStats(today);
    assertEquals(1, stats.totalPatients());
    assertEquals(1, stats.totalDoctors());
    assertEquals(1, stats.completedAppointments());
    assertEquals(2500.0, stats.monthlyRevenue(), 0.01);
    assertEquals(4, notifications.get());

    ReportSummary monthly = reportService.generateMonthlyReport(YearMonth.from(today));
    Path csvOut = tempDir.resolve("monthly-report.csv");
    reportService.exportReportCsv(monthly, csvOut);
    assertTrue(Files.exists(csvOut));
    assertTrue(Files.readString(csvOut).contains("2500.00"));
  }
}
