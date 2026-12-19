# Clinic Appointment Management System — Final Project Report

**Course:** Software Construction  
**Team:** Muhammad Abdullah Rashid (71509) & Narmeen Ubaid (71508)  
**Version:** 1.0.0 | **Tech Stack:** Java 21 (Java 17+ target), JavaFX 21, Maven, Gson, JUnit 5, Mockito, SLF4J, Checkstyle, PMD, JaCoCo

---

## 1. Architecture & Design Patterns
The application uses a strict **three-layer architecture** with constructor-based dependency injection:
- **Presentation (`com.clinic.ui`)**: Thin JavaFX views (`DashboardView`, `PatientsView`, `DoctorsView`, `AppointmentsView`, `ReportsView`, `SettingsView`) delegating all rules to services and catching `ClinicException` in `DialogHelper`.
- **Service (`com.clinic.service`)**: `PatientService`, `DoctorService`, `AppointmentService`, `ReportService`, `SettingsService`, and `LegacyCsvImporter` enforcing validation, conflict detection, and lifecycle transitions.
- **Repository (`com.clinic.repository`)**: Generic `Repository<T, ID>` and `JsonListRepository<T, ID>` backed by JSON persistence.

**SOLID & Design Patterns:**
- **Strategy (`FeeCalculationStrategy`)**: `RegularFeeStrategy` (0%), `SeniorCitizenFeeStrategy` (20% for age >= 60), and `FollowUpFeeStrategy` (30%, highest precedence; non-stacking).
- **Observer (`DashboardSubject` / `DashboardObserver`)**: `DashboardNotifier` notifies `DashboardView` whenever patients, doctors, or appointments change.
- **Adapter (`FileStorageAdapter`)**: `JsonFileStorageAdapter` wraps Gson + Java NIO `Files` with `try-with-resources`.

## 2. Domain Rules
- **Double-Booking Prevention**: Two non-`CANCELLED` appointments for the same doctor and date overlap if `startA < endB && startB < endA`. Bookings outside doctor working days/hours throw `SchedulingConflictException`.
- **Status Lifecycle**: `PENDING` -> `COMPLETED` / `CANCELLED` / `MISSED`; `MISSED` -> `CANCELLED`; `COMPLETED` and `CANCELLED` are terminal.
- **Revenue**: Realized revenue counts `COMPLETED` appointments only; `PENDING` counts as projected revenue.

## 3. Quality, Refactoring & Testing Results (Labs 1–15)
- **Checkstyle (Google Java Style)**: `mvn checkstyle:check` -> **0 violations** (including `MethodLength <= 30` and `LineLength <= 100`).
- **PMD Before/After (Labs 4–6)**: Refactored `LegacyCsvImporter` (extracted `CsvPatientRowParser`, introduced `CsvImportOptions` Parameter Object, `PatientNoteDecorator` polymorphism, `Patient.isSeniorCitizen` Move Method, and `Reader` seam). PMD `NcssCount=31` and `CyclomaticComplexity=20` violations were reduced to **0 violations** in `LegacyCsvImporter`.
- **Automated Tests (Labs 11–13)**: **25/25 tests passing** (0 failures, 0 skipped), covering TDD fee decision tables & age boundaries, Mockito unit tests, characterization tests, and end-to-end JSON integration tests.
- **JaCoCo Coverage Gate**: `com.clinic.service` **91.6%** (350/382 lines), `com.clinic.repository` **95.0%** (38/40 lines) — exceeding the 70% threshold.
- **DevOps (Lab 14)**: `.github/workflows/ci.yml` enforces `mvn -B verify pmd:pmd` and uploads artifacts; multi-stage `Dockerfile` builds and packages `app.jar`.
