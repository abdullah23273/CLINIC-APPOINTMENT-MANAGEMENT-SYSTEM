package com.clinic.service;

import com.clinic.exception.StorageException;
import com.clinic.model.Patient;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Refactored CSV patient importer with Reader seam, Parameter Object, and extracted row parser.
 */
public class LegacyCsvImporter {

  private static final Logger LOG = LoggerFactory.getLogger(LegacyCsvImporter.class);

  /**
   * Imports patients from a file path by opening a UTF-8 reader and delegating to the seam.
   */
  public List<Patient> importPatients(Path filePath, CsvImportOptions options) {
    try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
      return importPatients(reader, options);
    } catch (IOException ex) {
      LOG.error("Failed to import patients from CSV: {}", filePath, ex);
      throw new StorageException("Could not read CSV file: " + filePath.getFileName(), ex);
    }
  }

  /**
   * Testable seam accepting any Reader and CsvImportOptions.
   */
  public List<Patient> importPatients(Reader source, CsvImportOptions options) {
    List<Patient> patients = new ArrayList<>();
    CsvPatientRowParser parser = new CsvPatientRowParser(options);
    try (BufferedReader reader = new BufferedReader(source)) {
      readAllRows(reader, options.skipHeader(), parser, patients);
    } catch (IOException ex) {
      LOG.error("Failed reading CSV stream", ex);
      throw new StorageException("Could not read CSV stream.", ex);
    }
    return patients;
  }

  private void readAllRows(
      BufferedReader reader,
      boolean skipHeader,
      CsvPatientRowParser parser,
      List<Patient> patients) throws IOException {
    String line;
    int lineNumber = 0;
    while ((line = reader.readLine()) != null) {
      lineNumber++;
      if (skipHeader && lineNumber == 1) {
        continue;
      }
      parser.parse(line).ifPresent(patients::add);
    }
  }
}
