package com.clinic.service;

import com.clinic.exception.StorageException;
import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.DashboardStats;
import com.clinic.model.Doctor;
import com.clinic.model.Patient;
import com.clinic.model.ReportSummary;
import com.clinic.repository.Repository;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Generates live dashboard statistics, daily/monthly reports, and CSV exports.
 */
public class ReportService {

  private static final Logger LOG = LoggerFactory.getLogger(ReportService.class);

  private final Repository<Patient, String> patientRepo;
  private final Repository<Doctor, String> doctorRepo;
  private final Repository<Appointment, String> appointmentRepo;

  public ReportService(
      Repository<Patient, String> patientRepo,
      Repository<Doctor, String> doctorRepo,
      Repository<Appointment, String> appointmentRepo) {
    this.patientRepo = patientRepo;
    this.doctorRepo = doctorRepo;
    this.appointmentRepo = appointmentRepo;
  }

  /**
   * Computes live dashboard metrics for the specified reference date.
   */
  public DashboardStats getDashboardStats(LocalDate today) {
    List<Patient> patients = patientRepo.findAll();
    List<Doctor> doctors = doctorRepo.findAll();
    List<Appointment> appointments = appointmentRepo.findAll();
    YearMonth currentMonth = YearMonth.from(today);

    long todayCount = appointments.stream()
        .filter(a -> today.equals(a.getDate()) && a.getStatus() != AppointmentStatus.CANCELLED)
        .count();
    long pending = appointments.stream()
        .filter(a -> a.getStatus() == AppointmentStatus.PENDING)
        .count();
    long completed = appointments.stream()
        .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
        .count();
    double monthlyRevenue = appointments.stream()
        .filter(a -> a.getDate() != null && YearMonth.from(a.getDate()).equals(currentMonth))
        .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED)
        .mapToDouble(Appointment::getFeeCharged)
        .sum();

    return new DashboardStats(
        patients.size(), doctors.size(), todayCount, pending, completed, monthlyRevenue);
  }

  /**
   * Generates a daily appointment and revenue summary for the given date.
   */
  public ReportSummary generateDailyReport(LocalDate date) {
    List<Appointment> filtered = appointmentRepo.findAll().stream()
        .filter(a -> date.equals(a.getDate()))
        .toList();
    return summarize("Daily: " + date, filtered);
  }

  /**
   * Generates a monthly appointment and revenue summary for the given year-month.
   */
  public ReportSummary generateMonthlyReport(YearMonth month) {
    List<Appointment> filtered = appointmentRepo.findAll().stream()
        .filter(a -> a.getDate() != null && YearMonth.from(a.getDate()).equals(month))
        .toList();
    return summarize("Monthly: " + month, filtered);
  }

  /**
   * Exports a report summary to a CSV file using try-with-resources.
   */
  public void exportReportCsv(ReportSummary summary, Path outputPath) {
    try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
      writer.write("Period,Total,Completed,Pending,Cancelled,Missed,"
          + "RealizedRevenue,PendingRevenue");
      writer.newLine();
      writer.write(String.format("%s,%d,%d,%d,%d,%d,%.2f,%.2f",
          summary.periodLabel(), summary.totalAppointments(), summary.completedCount(),
          summary.pendingCount(), summary.cancelledCount(), summary.missedCount(),
          summary.realizedRevenue(), summary.pendingRevenue()));
      writer.newLine();
      LOG.info("Exported report CSV to {}", outputPath);
    } catch (IOException ex) {
      LOG.error("Failed exporting report CSV to {}", outputPath, ex);
      throw new StorageException("Could not export report CSV.", ex);
    }
  }

  private ReportSummary summarize(String label, List<Appointment> list) {
    int completed = countByStatus(list, AppointmentStatus.COMPLETED);
    int pending = countByStatus(list, AppointmentStatus.PENDING);
    int cancelled = countByStatus(list, AppointmentStatus.CANCELLED);
    int missed = countByStatus(list, AppointmentStatus.MISSED);
    double realized = sumRevenueByStatus(list, AppointmentStatus.COMPLETED);
    double projected = sumRevenueByStatus(list, AppointmentStatus.PENDING);
    return new ReportSummary(
        label, list.size(), completed, pending, cancelled, missed, realized, projected);
  }

  private int countByStatus(List<Appointment> list, AppointmentStatus status) {
    return (int) list.stream().filter(a -> a.getStatus() == status).count();
  }

  private double sumRevenueByStatus(List<Appointment> list, AppointmentStatus status) {
    return list.stream()
        .filter(a -> a.getStatus() == status)
        .mapToDouble(Appointment::getFeeCharged)
        .sum();
  }
}
