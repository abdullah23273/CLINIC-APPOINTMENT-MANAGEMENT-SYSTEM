package com.clinic.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.clinic.exception.EntityNotFoundException;
import com.clinic.exception.ValidationException;
import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.AppointmentType;
import com.clinic.model.Doctor;
import com.clinic.model.DoctorAvailability;
import com.clinic.model.Patient;
import com.clinic.pattern.DashboardNotifier;
import com.clinic.repository.Repository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PatientAndDoctorServiceTest {

  @Mock
  private Repository<Patient, String> patientRepo;
  @Mock
  private Repository<Doctor, String> doctorRepo;
  @Mock
  private Repository<Appointment, String> appointmentRepo;

  @ParameterizedTest(name = "invalid patient: name={0}, phone={1}, email={2}")
  @CsvSource({
      "'', 0300-1234567, user@clinic.pk",
      "Ali, 123, user@clinic.pk",
      "Ali, 0300-1234567, invalid-email"
  })
  void rejectsInvalidPatientInputs(String name, String phone, String email) {
    PatientService service = new PatientService(patientRepo, new DashboardNotifier());
    assertThrows(ValidationException.class, () ->
        service.savePatient(null, name, phone, email, LocalDate.of(1995, 1, 1), ""));
  }

  @Test
  void rejectsFutureBirthDateAndMissingDelete() {
    PatientService service = new PatientService(patientRepo, new DashboardNotifier());
    assertThrows(ValidationException.class, () ->
        service.savePatient(null, "Ali", "0300-1234567", "a@b.com",
            LocalDate.now().plusDays(1), ""));
    when(patientRepo.deleteById("NONE")).thenReturn(false);
    assertThrows(EntityNotFoundException.class, () -> service.deletePatient("NONE"));
  }

  @Test
  void computesAvailableSlotsExcludingBookedAppointments() {
    LocalDate monday = LocalDate.of(2026, 12, 21);
    DoctorAvailability availability = new DoctorAvailability(
        EnumSet.of(DayOfWeek.MONDAY), LocalTime.of(9, 0), LocalTime.of(10, 0), 30);
    Doctor doctor = new Doctor("DOC-1", "Dr. A", "0300-1234567", "d@c.pk",
        "GP", 1500.0, availability);
    Appointment booked = new Appointment("APT-1", "PAT-1", "DOC-1", monday,
        LocalTime.of(9, 0), LocalTime.of(9, 30), AppointmentType.REGULAR,
        AppointmentStatus.PENDING, 1500.0, "Regular", "");

    when(doctorRepo.findById("DOC-1")).thenReturn(Optional.of(doctor));
    when(appointmentRepo.findAll()).thenReturn(List.of(booked));

    DoctorService doctorService = new DoctorService(
        doctorRepo, appointmentRepo, new DashboardNotifier());
    List<LocalTime> slots = doctorService.getAvailableSlots("DOC-1", monday);

    assertEquals(List.of(LocalTime.of(9, 30)), slots);
  }
}
