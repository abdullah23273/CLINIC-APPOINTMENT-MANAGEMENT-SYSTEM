# Lab 15: Demo Script, Review Checklist & Retrospective

## 1. Live Demo Script
1. **Launch**: Run `java -jar target/clinic-appointment-system-1.0.0.jar` to open the Dashboard with seeded data.
2. **Patient CRUD & Validation**: Open **Patients**, try saving with an invalid email to demonstrate friendly error dialog (`ValidationException`), then save a senior citizen patient (DOB <= 1966).
3. **Doctor & Availability**: Open **Doctors**, inspect working days and 30-minute slot configuration.
4. **Appointment Booking & Double-Booking Prevention**: Open **Appointments**, select a doctor and date, observe available slots and live Fee Preview (Regular vs Senior 20% vs Follow-up 30%), book a slot, and verify it disappears from available slots.
5. **Status & Observer Update**: Mark an appointment `COMPLETED`, switch to **Dashboard** and verify live stats & monthly revenue updated automatically.
6. **Reports & CSV Export**: Open **Reports**, generate Daily and Monthly summaries, and export CSV.

## 2. Code Review Checklist
- [x] Three-layer architecture (UI -> Service -> Repository) with constructor DI.
- [x] Google Java Style enforced (`mvn checkstyle:check` = 0 violations).
- [x] Methods <= 30 lines and cyclomatic complexity <= 10.
- [x] Custom exceptions (`ValidationException`, `SchedulingConflictException`, `EntityNotFoundException`, `StorageException`) + SLF4J logging.
- [x] `try-with-resources` used for all file/stream I/O.
- [x] JaCoCo line coverage >= 70% on `service` (91.6%) and `repository` (95.0%).

## 3. Team Retrospective
- **What went well**: Separating domain logic from JavaFX views made unit and integration testing fast and reliable; Strategy and Observer patterns kept fee rules and dashboard refreshes clean.
- **What was challenging**: Tuning PMD 7 rulesets (`NcssCount`) and ensuring every UI builder helper stayed under 30 lines for Checkstyle.
- **Action items for future iterations**: Add JavaFX UI smoke tests with TestFX and support recurring appointment series.
