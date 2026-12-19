# Clinic Appointment Management System

A JavaFX 21 desktop application for managing clinic patients, doctors, availability schedules, appointment bookings, discounted fee calculation, and daily/monthly reports.

**Team:**
- Muhammad Abdullah Rashid (71509)
- Narmeen Ubaid (71508)

## Technology Stack
- Java 21 (compiled with `--release 17` for Java 17+ compatibility)
- JavaFX 21
- Maven (Shade, Checkstyle, PMD, JaCoCo, Surefire)
- JSON file persistence (Gson + Java NIO)
- JUnit 5 & Mockito
- SLF4J + Logback

## Domain Rules
1. **Overlapping Appointments**: Two active (non-`CANCELLED`) appointments for the same doctor on the same date conflict if `startA < endB && startB < endA`. Bookings outside the doctor's configured working days/hours are rejected with `SchedulingConflictException`.
2. **Fee & Discount Precedence (Non-Stacking)**:
   - Follow-up appointment: **30% discount** (highest precedence)
   - Senior citizen (age >= 60 on appointment date): **20% discount**
   - Regular appointment: **0% discount**
3. **Appointment Statuses**:
   - `PENDING` -> `COMPLETED`, `CANCELLED`, or `MISSED`
   - `MISSED` -> `CANCELLED`
   - `COMPLETED` and `CANCELLED` are terminal (cannot be edited or transitioned).
4. **Revenue Calculations**:
   - **Realized Revenue**: sum of `feeCharged` for `COMPLETED` appointments.
   - **Projected Revenue**: sum of `feeCharged` for `PENDING` appointments.
   - `CANCELLED` and `MISSED` appointments contribute `0.00` to revenue.

## Setup & Commands
```bash
# Run Checkstyle, unit/integration tests, JaCoCo 70% coverage gate, and build executable JAR
mvn clean verify

# Generate PMD quality report
mvn pmd:pmd

# Run the executable JAR
java -jar target/clinic-appointment-system-1.0.0.jar
```

## Project Structure
- `src/main/java/com/clinic/model` — Domain entities (`Person`, `Patient`, `Doctor`, `DoctorAvailability`, `Appointment`, `ClinicSettings`)
- `src/main/java/com/clinic/pattern` — Strategy (`FeeCalculationStrategy`), Observer (`DashboardObserver`), Adapter (`FileStorageAdapter`)
- `src/main/java/com/clinic/repository` — `Repository<T, ID>` and JSON implementations
- `src/main/java/com/clinic/service` — Business logic, validation, reporting, CSV importer
- `src/main/java/com/clinic/ui` — Thin JavaFX views and `DialogHelper`
- `docs/` — UML diagram, Lab 3–15 reports, and PMD before/after outputs
