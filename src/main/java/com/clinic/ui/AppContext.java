package com.clinic.ui;

import com.clinic.pattern.DashboardNotifier;
import com.clinic.pattern.JsonFileStorageAdapter;
import com.clinic.repository.JsonAppointmentRepository;
import com.clinic.repository.JsonDoctorRepository;
import com.clinic.repository.JsonPatientRepository;
import com.clinic.repository.JsonSettingsRepository;
import com.clinic.service.AppointmentService;
import com.clinic.service.DoctorService;
import com.clinic.service.LegacyCsvImporter;
import com.clinic.service.PatientService;
import com.clinic.service.ReportService;
import com.clinic.service.SampleDataSeeder;
import com.clinic.service.SettingsService;
import java.nio.file.Path;

/**
 * Dependency injection container wiring repositories, patterns, and services.
 */
public class AppContext {

  private final DashboardNotifier notifier;
  private final PatientService patientService;
  private final DoctorService doctorService;
  private final AppointmentService appointmentService;
  private final ReportService reportService;
  private final SettingsService settingsService;
  private final LegacyCsvImporter csvImporter;

  public AppContext(Path dataDir) {
    JsonFileStorageAdapter adapter = new JsonFileStorageAdapter();
    JsonPatientRepository patientRepo = new JsonPatientRepository(
        adapter, dataDir.resolve("patients.json"));
    JsonDoctorRepository doctorRepo = new JsonDoctorRepository(
        adapter, dataDir.resolve("doctors.json"));
    JsonAppointmentRepository appointmentRepo = new JsonAppointmentRepository(
        adapter, dataDir.resolve("appointments.json"));
    JsonSettingsRepository settingsRepo = new JsonSettingsRepository(
        adapter, dataDir.resolve("settings.json"));

    this.notifier = new DashboardNotifier();
    this.patientService = new PatientService(patientRepo, notifier);
    this.doctorService = new DoctorService(doctorRepo, appointmentRepo, notifier);
    this.appointmentService = new AppointmentService(
        appointmentRepo, patientRepo, doctorRepo, notifier);
    this.reportService = new ReportService(patientRepo, doctorRepo, appointmentRepo);
    this.settingsService = new SettingsService(settingsRepo);
    this.csvImporter = new LegacyCsvImporter();

    SampleDataSeeder.seedIfEmpty(patientService, doctorService, appointmentService);
  }

  public DashboardNotifier getNotifier() {
    return notifier;
  }

  public PatientService getPatientService() {
    return patientService;
  }

  public DoctorService getDoctorService() {
    return doctorService;
  }

  public AppointmentService getAppointmentService() {
    return appointmentService;
  }

  public ReportService getReportService() {
    return reportService;
  }

  public SettingsService getSettingsService() {
    return settingsService;
  }

  public LegacyCsvImporter getCsvImporter() {
    return csvImporter;
  }
}
