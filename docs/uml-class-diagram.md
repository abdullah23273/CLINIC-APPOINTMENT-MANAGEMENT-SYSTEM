# Clinic Appointment Management System — UML Class Diagram (Lab 2)

## Layered Architecture Overview

The system follows a strict three-layer architecture with constructor-based dependency injection:

1. **Presentation Layer (`com.clinic.ui`)**: JavaFX views and thin controllers that delegate all business rules to services and handle exceptions with friendly user dialogs.
2. **Service Layer (`com.clinic.service`, `com.clinic.pattern`)**: Business logic, input validation, double-booking prevention, fee calculation (Strategy), dashboard notifications (Observer), and reporting.
3. **Repository Layer (`com.clinic.repository`, `com.clinic.pattern`)**: Generic repository interfaces and JSON file persistence via the Storage Adapter pattern.

## Class Diagram

```mermaid
classDiagram
    direction TB

    class Person {
        <<abstract>>
        -String id
        -String fullName
        -String phone
        -String email
        +getId() String
        +getFullName() String
        +getPhone() String
        +getEmail() String
    }

    class Patient {
        -LocalDate dateOfBirth
        -String notes
        +getDateOfBirth() LocalDate
        +isSeniorCitizen(LocalDate refDate) boolean
        +getAge(LocalDate refDate) int
    }

    class Doctor {
        -String specialization
        -double consultationFee
        -DoctorAvailability availability
        +getSpecialization() String
        +getConsultationFee() double
        +getAvailability() DoctorAvailability
    }

    class DoctorAvailability {
        -Set~DayOfWeek~ workingDays
        -LocalTime startTime
        -LocalTime endTime
        -int slotDurationMinutes
        +isAvailableOn(DayOfWeek day, LocalTime start, LocalTime end) boolean
        +generateSlots() List~LocalTime~
    }

    class Appointment {
        -String id
        -String patientId
        -String doctorId
        -LocalDate date
        -LocalTime startTime
        -LocalTime endTime
        -AppointmentType type
        -AppointmentStatus status
        -double feeCharged
        -String discountApplied
        -String notes
    }

    class Repository~T, ID~ {
        <<interface>>
        +save(T entity) T
        +findById(ID id) Optional~T~
        +findAll() List~T~
        +deleteById(ID id) boolean
        +existsById(ID id) boolean
    }

    class FileStorageAdapter {
        <<interface>>
        +readList(Path path, Type listType) List~T~
        +writeList(Path path, List~T~ items) void
    }

    class JsonFileStorageAdapter {
        -Gson gson
        +readList(Path path, Type listType) List~T~
        +writeList(Path path, List~T~ items) void
    }

    class JsonAppointmentRepository {
        -FileStorageAdapter storage
        -Path filePath
        +save(Appointment entity) Appointment
        +findAll() List~Appointment~
    }

    class FeeCalculationStrategy {
        <<interface>>
        +calculateFee(double baseFee) double
        +getDescription() String
    }

    class RegularFeeStrategy {
        +calculateFee(double baseFee) double
    }

    class SeniorCitizenFeeStrategy {
        +calculateFee(double baseFee) double
    }

    class FollowUpFeeStrategy {
        +calculateFee(double baseFee) double
    }

    class DashboardObserver {
        <<interface>>
        +onDashboardDataChanged() void
    }

    class AppointmentService {
        -Repository~Appointment, String~ appointmentRepo
        -Repository~Patient, String~ patientRepo
        -Repository~Doctor, String~ doctorRepo
        -List~DashboardObserver~ observers
        +bookAppointment(...) Appointment
        +updateAppointment(...) Appointment
        +updateStatus(String id, AppointmentStatus status) Appointment
        +addObserver(DashboardObserver observer) void
    }

    Person <|-- Patient
    Person <|-- Doctor
    Doctor *-- DoctorAvailability
    Appointment --> Patient : patientId
    Appointment --> Doctor : doctorId

    FileStorageAdapter <|.. JsonFileStorageAdapter
    Repository <|.. JsonAppointmentRepository
    JsonAppointmentRepository --> FileStorageAdapter

    FeeCalculationStrategy <|.. RegularFeeStrategy
    FeeCalculationStrategy <|.. SeniorCitizenFeeStrategy
    FeeCalculationStrategy <|.. FollowUpFeeStrategy

    AppointmentService --> Repository
    AppointmentService --> FeeCalculationStrategy
    AppointmentService o-- DashboardObserver
```
