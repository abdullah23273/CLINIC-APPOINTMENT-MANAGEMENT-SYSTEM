package com.clinic.service;

import com.clinic.model.AppointmentType;
import com.clinic.model.Doctor;
import com.clinic.model.DoctorAvailability;
import com.clinic.model.Patient;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;

/**
 * Seeds initial realistic clinic data when the application starts with an empty repository.
 */
public final class SampleDataSeeder {

  private SampleDataSeeder() {
  }

  /**
   * Populates sample doctors, patients, and appointments if none exist yet.
   */
  public static void seedIfEmpty(
      PatientService patientService,
      DoctorService doctorService,
      AppointmentService appointmentService) {
    if (!patientService.getAllPatients().isEmpty() || !doctorService.getAllDoctors().isEmpty()) {
      return;
    }
    Patient p1 = patientService.savePatient("PAT-1001", "Ayesha Tariq", "0300-1122334",
        "ayesha.tariq@example.com", LocalDate.of(1994, 5, 14), "Regular checkup");
    Patient p2 = patientService.savePatient("PAT-1002", "Tariq Mahmood", "0321-4455667",
        "tariq.mahmood@example.com", LocalDate.of(1958, 8, 20), "Hypertension follow-up");

    DoctorAvailability weekdayMorning = new DoctorAvailability(
        EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY),
        LocalTime.of(9, 0), LocalTime.of(17, 0), 30);
    Doctor d1 = doctorService.saveDoctor("DOC-2001", "Dr. Sanaullah Malik", "0333-7788990",
        "sanaullah@careplus.pk", "General Physician", 2000.0, weekdayMorning);
    doctorService.saveDoctor("DOC-2002", "Dr. Hira Nadeem", "0345-9900112",
        "hira@careplus.pk", "Cardiology", 3500.0, weekdayMorning);

    LocalDate bookingDate = nextWorkingDay(LocalDate.now());
    appointmentService.bookAppointment(p1.getId(), d1.getId(), bookingDate,
        LocalTime.of(9, 0), LocalTime.of(9, 30), AppointmentType.REGULAR, "Annual physical");
    appointmentService.bookAppointment(p2.getId(), d1.getId(), bookingDate,
        LocalTime.of(9, 30), LocalTime.of(10, 0), AppointmentType.FOLLOW_UP, "BP review");
  }

  private static LocalDate nextWorkingDay(LocalDate start) {
    LocalDate date = start;
    while (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
      date = date.plusDays(1);
    }
    return date;
  }
}
