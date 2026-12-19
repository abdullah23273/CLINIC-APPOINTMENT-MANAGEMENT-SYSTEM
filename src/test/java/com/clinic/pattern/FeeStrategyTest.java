package com.clinic.pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.clinic.model.AppointmentType;
import com.clinic.model.Patient;
import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * TDD & Decision-Table / Boundary-Value tests for FeeCalculationStrategy.
 */
class FeeStrategyTest {

  private static final LocalDate APPT_DATE = LocalDate.of(2026, 12, 19);

  @ParameterizedTest(name = "type={0}, dob={1}, baseFee={2} -> expected={3}")
  @CsvSource({
      "REGULAR,   1990-01-01, 2000.0, 2000.0",
      "REGULAR,   1966-12-20, 2000.0, 2000.0",
      "REGULAR,   1966-12-19, 2000.0, 1600.0",
      "REGULAR,   1950-05-01, 2000.0, 1600.0",
      "FOLLOW_UP, 1990-01-01, 2000.0, 1400.0",
      "FOLLOW_UP, 1950-05-01, 2000.0, 1400.0"
  })
  void decisionTableAndSeniorAgeBoundary(
      AppointmentType type,
      LocalDate dob,
      double baseFee,
      double expectedFee) {
    Patient patient = new Patient("P-1", "Test Patient", "0300-1234567",
        "test@clinic.pk", dob, "");
    FeeCalculationStrategy strategy = FeeStrategyFactory.resolve(type, patient, APPT_DATE);
    assertEquals(expectedFee, strategy.calculateFee(baseFee), 0.01);
  }
}
