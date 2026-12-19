package com.clinic.service;

import java.time.LocalDate;

/**
 * Parameter object encapsulating CSV patient import configuration and seam date.
 */
public record CsvImportOptions(
    boolean skipHeader,
    boolean trimFields,
    boolean appendSeniorNote,
    String fallbackPhone,
    String fallbackEmail,
    LocalDate referenceDate) {

  /**
   * Creates default import options using today's date as the reference date.
   */
  public static CsvImportOptions defaults() {
    return new CsvImportOptions(true, true, true, "000-000", "unknown@clinic.local",
        LocalDate.now());
  }
}
