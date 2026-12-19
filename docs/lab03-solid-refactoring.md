# Lab 3: SOLID Principles & Design Patterns

## 1. Demonstrating & Fixing SRP and OCP Violations

### Single Responsibility Principle (SRP)
- **Initial Violation**: In an unrefactored design (illustrated in `LegacyCsvImporter` before refactoring), a single class handled file I/O (`FileReader`), CSV line splitting, field trimming/fallback logic, age calculation, and `Patient` instantiation.
- **Refactored Solution**:
  - `FileStorageAdapter` / `JsonFileStorageAdapter` owns JSON file serialization and NIO I/O.
  - `JsonListRepository` and its subclasses own persistence CRUD operations.
  - `PatientService`, `DoctorService`, `AppointmentService`, and `ReportService` own domain validation and business rules.
  - `CsvImportOptions` (Parameter Object) and `CsvPatientRowParser` (Extracted Class) separate configuration, parsing, and file reading.

### Open/Closed Principle (OCP)
- **Initial Violation**: Calculating consultation fees with an `if / else if` chain checking appointment type and patient age inside `AppointmentService` requires modifying `AppointmentService` whenever a new discount tier (e.g., insurance or staff discount) is added.
- **Refactored Solution**: `FeeCalculationStrategy` defines a closed interface with open implementations (`RegularFeeStrategy`, `SeniorCitizenFeeStrategy`, `FollowUpFeeStrategy`). Adding a new fee rule only requires adding a new `FeeCalculationStrategy` implementation and registering it in `FeeStrategyFactory`.

### Remaining SOLID Principles
- **Liskov Substitution Principle (LSP)**: `Patient` and `Doctor` extend `Person` cleanly without breaking base contracts (`equals`/`hashCode` by ID, getters/setters). Any `Repository<T, ID>` or `FeeCalculationStrategy` implementation is substitutable without altering caller behavior.
- **Interface Segregation Principle (ISP)**: Focused interfaces (`FeeCalculationStrategy`, `DashboardObserver`, `DashboardSubject`, `FileStorageAdapter`, `Repository<T, ID>`) ensure classes only depend on the methods they use.
- **Dependency Inversion Principle (DIP)**: High-level services (`AppointmentService`, `PatientService`, `DoctorService`) depend on `Repository<T, ID>` and `FeeCalculationStrategy` abstractions injected via constructors, not concrete file-system classes.

## 2. Three Justified Design Patterns
1. **Strategy (`FeeCalculationStrategy`)**: Encapsulates Regular (0%), Senior Citizen (20%), and Follow-up (30%) fee rules with clear non-stacking precedence (Follow-up > Senior Citizen > Regular).
2. **Observer (`DashboardSubject` / `DashboardObserver`)**: Decouples `AppointmentService`, `PatientService`, and `DoctorService` mutations from the JavaFX Dashboard UI so statistics refresh automatically without tight coupling.
3. **Adapter (`FileStorageAdapter` / `JsonFileStorageAdapter`)**: Adapts Gson and Java NIO `Files` to a simple repository-friendly storage interface, making persistence swappable and testable.
