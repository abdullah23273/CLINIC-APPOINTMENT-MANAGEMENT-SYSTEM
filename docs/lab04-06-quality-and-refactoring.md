# Labs 4–6: Code Smells, Refactoring, PMD Reports & Characterization Tests

## 1. Identified Code Smells & Refactorings Applied

| # | Code Smell | Location (Before) | Refactoring Technique | Outcome (After) |
|---|------------|-------------------|------------------------|-----------------|
| 1 | Long Method (`NcssCount=31`) | `LegacyCsvImporter.importPatients` | **Extract Method** (`readAllRows`, `buildPatient`, `readField`, `parseDate`) | All methods < 25 NCSS / <= 30 lines |
| 2 | High Cyclomatic Complexity (`20`) | `LegacyCsvImporter.importPatients` | **Extract Class** (`CsvPatientRowParser`) + early returns | Complexity <= 10 per method |
| 3 | Long Parameter List (6 params) | `LegacyCsvImporter.importPatients` | **Parameter Object** (`CsvImportOptions` record) | Clean 2-parameter API |
| 4 | Divergent Change / SRP Violation | `LegacyCsvImporter` | **Extract Class** (`CsvPatientRowParser`) | Parsing separated from I/O |
| 5 | Conditional Branching for Behavior | `if (defaultSeniorNote)` block | **Replace Conditional with Polymorphism** (`PatientNoteDecorator`) | `PlainNoteDecorator` & `SeniorNoteDecorator` |
| 6 | Feature Envy & Inaccurate Age Check | `LocalDate.now().getYear() - dob.getYear() >= 60` | **Move Method** to `Patient.isSeniorCitizen(LocalDate)` | Accurate `Period.between` check in domain model |
| 7 | Untestable Hardcoded File I/O | `new FileReader(filePath, ...)` | **Introduce Seam** (`importPatients(Reader, CsvImportOptions)`) | Unit testable with `StringReader` |
| 8 | Cryptic Abbreviations | `res`, `br`, `lineNo` | **Rename** (`patients`, `reader`, `lineNumber`) | Self-documenting names |
| 9 | Dead Code / Unused Variable | `unusedAuditTag = "LEGACY_IMPORT"` | Remove unused variable | Zero dead variables |
| 10 | Collapsible `if` Statements | Nested `if (defaultSeniorNote) { if (...) }` | Guard clauses & early returns | Shallow nesting |
| 11 | Duplicated JSON CRUD Logic | Entity repositories | **Extract Superclass** (`JsonListRepository<T, ID>`) | Shared CRUD in one place |

## 2. PMD Before / After Reports
- **Before**: `docs/reports/pmd-before.xml` & `docs/reports/pmd-before.html` (captured `NcssCount=31`, `CyclomaticComplexity=20`, `CollapsibleIfStatements` in `LegacyCsvImporter`, plus `ExcessiveParameterList` in constructors).
- **After**: `docs/reports/pmd-after.xml` & `docs/reports/pmd-after.html` (all `LegacyCsvImporter` violations eliminated).

## 3. Characterization Tests & Seams (Lab 6)
- `LegacyCsvImporterCharacterizationTest` pins down header skipping, whitespace trimming, phone/email fallbacks, default DOB (`1990-01-01`), and senior note tagging.
- Introducing the `Reader` seam and `referenceDate` in `CsvImportOptions` enables deterministic in-memory testing without touching the filesystem or system clock.
