package com.clinic.service;

import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.AppointmentType;
import com.clinic.model.Doctor;
import com.clinic.model.DoctorAvailability;
import com.clinic.model.Patient;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Seeds a realistic fictional demonstration dataset when the JSON repositories are empty.
 */
public final class SampleDataSeeder {

  private static final String[] FIRST_NAMES = {
      "Ayesha", "Tariq", "Zainab", "Bilal", "Fatima", "Usman", "Hina", "Hamza",
      "Sana", "Omar", "Mariam", "Saad", "Nadia", "Faisal", "Amina", "Kamran",
      "Rabia", "Imran", "Sadia", "Waqas", "Mehwish", "Adnan", "Kiran", "Salman",
      "Noor", "Hassan"
  };

  private static final String[] LAST_NAMES = {
      "Khan", "Ahmed", "Malik", "Raza", "Siddiqui", "Qureshi", "Chaudhry", "Butt",
      "Sheikh", "Javed", "Mirza", "Farooq", "Zafar", "Iqbal", "Hassan", "Mahmood"
  };

  private static final String[] PATIENT_NOTES = {
      "Annual physical checkup", "Hypertension monitoring", "Seasonal allergy follow-up",
      "Type 2 diabetes review", "Migraine consultation", "Routine blood pressure check",
      "Post-viral recovery", "Joint pain assessment", "Thyroid panel review",
      "General wellness screening"
  };

  private static final String[][] DOCTOR_PROFILES = {
      {"Dr. Sanaullah Malik", "General Physician", "2000"},
      {"Dr. Hira Nadeem", "Cardiology", "3500"},
      {"Dr. Asadullah Qureshi", "Dermatology", "2500"},
      {"Dr. Mehreen Fatima", "Pediatrics", "2200"},
      {"Dr. Kamran Siddiqui", "Orthopedics", "3000"},
      {"Dr. Nadia Farooq", "Neurology", "4000"},
      {"Dr. Tariq Javed", "ENT", "2400"},
      {"Dr. Ayesha Mahmood", "Gynecology", "3200"},
      {"Dr. Bilal Chaudhry", "Ophthalmology", "2600"},
      {"Dr. Zainab Raza", "Psychiatry", "3500"},
      {"Dr. Usman Sheikh", "Endocrinology", "3300"},
      {"Dr. Rabia Iqbal", "Pulmonology", "2800"},
      {"Dr. Faisal Mirza", "Gastroenterology", "3400"},
      {"Dr. Kiran Zafar", "Dentistry", "1800"}
  };

  private SampleDataSeeder() {
  }

  /**
   * Populates 52 fictional patients, 14 doctors, and 112 interconnected appointments when empty.
   */
  public static void seedIfEmpty(
      PatientService patientService,
      DoctorService doctorService,
      AppointmentService appointmentService) {
    if (!patientService.getAllPatients().isEmpty() || !doctorService.getAllDoctors().isEmpty()) {
      return;
    }
    List<Patient> patients = seedPatients(patientService);
    List<Doctor> doctors = seedDoctors(doctorService);
    seedAppointments(appointmentService, patients, doctors);
  }

  private static List<Patient> seedPatients(PatientService patientService) {
    List<Patient> patients = new ArrayList<>();
    for (int i = 0; i < 52; i++) {
      String id = String.format("PAT-%04d", 1001 + i);
      String fullName = FIRST_NAMES[i % FIRST_NAMES.length] + " "
          + LAST_NAMES[(i * 3) % LAST_NAMES.length];
      String phone = String.format("03%02d-%07d", 10 + (i % 35), 1100000 + i * 137);
      String email = "patient" + (1001 + i) + "@demo.clinic.local";
      int birthYear = (i % 4 == 0) ? (1950 + (i % 15)) : (1972 + (i % 32));
      LocalDate dob = LocalDate.of(birthYear, 1 + (i % 12), 1 + (i % 27));
      String note = PATIENT_NOTES[i % PATIENT_NOTES.length];
      patients.add(patientService.savePatient(id, fullName, phone, email, dob, note));
    }
    return patients;
  }

  private static List<Doctor> seedDoctors(DoctorService doctorService) {
    List<Doctor> doctors = new ArrayList<>();
    Set<DayOfWeek> workingDays = EnumSet.of(
        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);
    for (int i = 0; i < DOCTOR_PROFILES.length; i++) {
      String id = String.format("DOC-%04d", 2001 + i);
      String[] profile = DOCTOR_PROFILES[i];
      String phone = String.format("0333-%07d", 5500000 + i * 241);
      String email = "doctor" + (2001 + i) + "@demo.clinic.local";
      DoctorAvailability availability = new DoctorAvailability(
          workingDays, LocalTime.of(9, 0), LocalTime.of(17, 0), 30);
      doctors.add(doctorService.saveDoctor(
          id, profile[0], phone, email, profile[1], Double.parseDouble(profile[2]), availability));
    }
    return doctors;
  }

  private static void seedAppointments(
      AppointmentService appointmentService,
      List<Patient> patients,
      List<Doctor> doctors) {
    List<LocalDate> dates = buildWorkingDates(LocalDate.now());
    int index = 0;
    for (int d = 0; d < dates.size(); d++) {
      LocalDate date = dates.get(d);
      for (int slotIdx = 0; slotIdx < 8; slotIdx++) {
        Patient patient = patients.get(index % patients.size());
        Doctor doctor = doctors.get((d * 3 + slotIdx) % doctors.size());
        LocalTime start = LocalTime.of(9 + (slotIdx / 2), (slotIdx % 2) * 30);
        AppointmentType type = (index % 3 == 0)
            ? AppointmentType.FOLLOW_UP : AppointmentType.REGULAR;
        Appointment booked = appointmentService.bookAppointment(
            patient.getId(), doctor.getId(), date, start, start.plusMinutes(30),
            type, "Demo visit #" + (index + 1));
        applyDemoStatus(appointmentService, booked, date, index);
        index++;
      }
    }
  }

  private static void applyDemoStatus(
      AppointmentService appointmentService,
      Appointment booked,
      LocalDate date,
      int index) {
    LocalDate today = LocalDate.now();
    if (date.isBefore(today)) {
      AppointmentStatus pastStatus = switch (index % 10) {
        case 0 -> AppointmentStatus.CANCELLED;
        case 1 -> AppointmentStatus.MISSED;
        default -> AppointmentStatus.COMPLETED;
      };
      appointmentService.updateStatus(booked.getId(), pastStatus);
    } else if (date.equals(today) && index % 4 == 0) {
      appointmentService.updateStatus(booked.getId(), AppointmentStatus.COMPLETED);
    } else if (index % 11 == 0) {
      appointmentService.updateStatus(booked.getId(), AppointmentStatus.CANCELLED);
    }
  }

  private static List<LocalDate> buildWorkingDates(LocalDate today) {
    List<LocalDate> dates = new ArrayList<>();
    LocalDate cursor = today.minusDays(11);
    while (dates.size() < 14) {
      if (cursor.getDayOfWeek() != DayOfWeek.SUNDAY) {
        dates.add(cursor);
      }
      cursor = cursor.plusDays(1);
    }
    return dates;
  }
}
