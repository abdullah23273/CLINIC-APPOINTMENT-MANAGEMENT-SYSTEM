package com.clinic.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.clinic.exception.StorageException;
import com.clinic.model.Patient;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LegacyCsvImporterCharacterizationTest {

  @TempDir
  Path tempDir;

  @Test
  void characterizesImportFromFileWithHeaderFallbacksAndSeniorNote() throws IOException {
    Path csv = tempDir.resolve("patients.csv");
    String content = String.join("\n",
        "id,name,phone,email,dob,notes",
        " P-1 , Ali Khan , , ,1955-04-10,Regular checkup",
        "P-2,Sara Ahmed,03001234567,sara@example.com,,",
        "bad-row-only-two-cols,ignored",
        "   ");
    Files.writeString(csv, content, StandardCharsets.UTF_8);

    LegacyCsvImporter importer = new LegacyCsvImporter();
    CsvImportOptions options = new CsvImportOptions(
        true, true, true, "000-000", "unknown@clinic.local", LocalDate.of(2026, 12, 19));
    List<Patient> patients = importer.importPatients(csv, options);

    assertEquals(2, patients.size());
    Patient p1 = patients.get(0);
    assertEquals("P-1", p1.getId());
    assertEquals("Ali Khan", p1.getFullName());
    assertEquals("000-000", p1.getPhone());
    assertEquals("unknown@clinic.local", p1.getEmail());
    assertEquals(LocalDate.of(1955, 4, 10), p1.getDateOfBirth());
    assertTrue(p1.getNotes().contains("(Senior)"));

    Patient p2 = patients.get(1);
    assertEquals(LocalDate.of(1990, 1, 1), p2.getDateOfBirth());
    assertEquals("", p2.getNotes());
  }

  @Test
  void importsInMemoryViaReaderSeamWithoutFilesystem() {
    String csv = "P-10,Zainab Raza,03110000000,z@clinic.pk,1960-01-01,";
    CsvImportOptions options = new CsvImportOptions(
        false, true, true, "000-000", "none", LocalDate.of(2026, 12, 19));
    LegacyCsvImporter importer = new LegacyCsvImporter();

    List<Patient> patients = importer.importPatients(new StringReader(csv), options);

    assertEquals(1, patients.size());
    assertEquals("Senior", patients.get(0).getNotes());
  }

  @Test
  void throwsStorageExceptionWhenFileMissing() {
    LegacyCsvImporter importer = new LegacyCsvImporter();
    Path missing = tempDir.resolve("missing.csv");
    assertThrows(StorageException.class,
        () -> importer.importPatients(missing, CsvImportOptions.defaults()));
  }
}
