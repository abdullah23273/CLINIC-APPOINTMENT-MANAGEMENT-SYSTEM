package com.clinic.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.clinic.exception.EntityNotFoundException;
import com.clinic.exception.SchedulingConflictException;
import com.clinic.exception.ValidationException;
import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.AppointmentType;
import com.clinic.model.Doctor;
import com.clinic.model.DoctorAvailability;
import com.clinic.model.Patient;
import com.clinic.pattern.DashboardNotifier;
import com.clinic.pattern.DashboardObserver;
import com.clinic.repository.Repository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

  private static final LocalDate MONDAY = LocalDate.of(2026, 12, 21);

  @Mock
  private Repository<Appointment, String> appointmentRepo;
  @Mock
  private Repository<Patient, String> patientRepo;
  @Mock
  private Repository<Doctor, String> doctorRepo;

  private DashboardNotifier notifier;
  private AppointmentService service;
  private Patient seniorPatient;
  private Doctor doctor;

  @BeforeEach
  void setUp() {
    notifier = new DashboardNotifier();
    service = new AppointmentService(appointmentRepo, patientRepo, doctorRepo, notifier);
    seniorPatient = new Patient("PAT-1", "Tariq", "0300-1112233",
        "tariq@example.com", LocalDate.of(1955, 1, 1), "");
    DoctorAvailability availability = new DoctorAvailability(
        EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY),
        LocalTime.of(9, 0), LocalTime.of(17, 0), 30);
    doctor = new Doctor("DOC-1", "Dr. Sana", "0300-9998877",
        "sana@clinic.pk", "Cardiology", 3000.0, availability);
  }

  @Test
  void booksAppointmentAppliesSeniorDiscountAndNotifiesObserver() {
    DashboardObserver observer = mock(DashboardObserver.class);
    notifier.addObserver(observer);
    when(patientRepo.findById("PAT-1")).thenReturn(Optional.of(seniorPatient));
    when(doctorRepo.findById("DOC-1")).thenReturn(Optional.of(doctor));
    when(appointmentRepo.findAll()).thenReturn(List.of());
    when(appointmentRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

    Appointment booked = service.bookAppointment("PAT-1", "DOC-1", MONDAY,
        LocalTime.of(9, 0), LocalTime.of(9, 30), AppointmentType.REGULAR, "Checkup");

    assertEquals(2400.0, booked.getFeeCharged(), 0.01);
    assertEquals(AppointmentStatus.PENDING, booked.getStatus());
    verify(observer).onDashboardDataChanged();
  }

  @Test
  void preventsOverlappingAppointmentForSameDoctor() {
    Appointment existing = new Appointment("APT-1", "PAT-2", "DOC-1", MONDAY,
        LocalTime.of(9, 0), LocalTime.of(9, 30), AppointmentType.REGULAR,
        AppointmentStatus.PENDING, 3000.0, "Regular", "");
    when(patientRepo.findById("PAT-1")).thenReturn(Optional.of(seniorPatient));
    when(doctorRepo.findById("DOC-1")).thenReturn(Optional.of(doctor));
    when(appointmentRepo.findAll()).thenReturn(List.of(existing));

    assertThrows(SchedulingConflictException.class, () ->
        service.bookAppointment("PAT-1", "DOC-1", MONDAY,
            LocalTime.of(9, 15), LocalTime.of(9, 45), AppointmentType.REGULAR, ""));
  }

  @Test
  void allowsAdjacentSlotAndCancelledSlotReuse() {
    Appointment cancelled = new Appointment("APT-1", "PAT-2", "DOC-1", MONDAY,
        LocalTime.of(9, 0), LocalTime.of(9, 30), AppointmentType.REGULAR,
        AppointmentStatus.CANCELLED, 3000.0, "Regular", "");
    when(patientRepo.findById("PAT-1")).thenReturn(Optional.of(seniorPatient));
    when(doctorRepo.findById("DOC-1")).thenReturn(Optional.of(doctor));
    when(appointmentRepo.findAll()).thenReturn(List.of(cancelled));

    Appointment booked = service.bookAppointment("PAT-1", "DOC-1", MONDAY,
        LocalTime.of(9, 0), LocalTime.of(9, 30), AppointmentType.FOLLOW_UP, "");

    assertEquals(2100.0, booked.getFeeCharged(), 0.01);
  }

  @Test
  void rejectsBookingOutsideDoctorWorkingDay() {
    LocalDate sunday = LocalDate.of(2026, 12, 20);
    when(patientRepo.findById("PAT-1")).thenReturn(Optional.of(seniorPatient));
    when(doctorRepo.findById("DOC-1")).thenReturn(Optional.of(doctor));

    assertThrows(SchedulingConflictException.class, () ->
        service.bookAppointment("PAT-1", "DOC-1", sunday,
            LocalTime.of(9, 0), LocalTime.of(9, 30), AppointmentType.REGULAR, ""));
  }

  @Test
  void enforcesStatusTransitionsAndPendingOnlyEdits() {
    Appointment completed = new Appointment("APT-1", "PAT-1", "DOC-1", MONDAY,
        LocalTime.of(10, 0), LocalTime.of(10, 30), AppointmentType.REGULAR,
        AppointmentStatus.COMPLETED, 3000.0, "Regular", "");
    when(appointmentRepo.findById("APT-1")).thenReturn(Optional.of(completed));

    assertThrows(ValidationException.class,
        () -> service.updateStatus("APT-1", AppointmentStatus.PENDING));
    assertThrows(ValidationException.class,
        () -> service.updateAppointment("APT-1", MONDAY, LocalTime.of(11, 0),
            LocalTime.of(11, 30), AppointmentType.REGULAR, ""));
  }

  @Test
  void throwsEntityNotFoundWhenPatientMissing() {
    when(patientRepo.findById("MISSING")).thenReturn(Optional.empty());
    assertThrows(EntityNotFoundException.class, () ->
        service.bookAppointment("MISSING", "DOC-1", MONDAY,
            LocalTime.of(9, 0), LocalTime.of(9, 30), AppointmentType.REGULAR, ""));
  }
}
