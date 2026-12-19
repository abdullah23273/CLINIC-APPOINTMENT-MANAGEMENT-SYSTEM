package com.clinic.pattern;

import com.clinic.model.AppointmentType;
import com.clinic.model.Patient;
import java.time.LocalDate;

/**
 * Selects the appropriate FeeCalculationStrategy using non-stacking precedence:
 * Follow-up (30%) takes precedence over Senior Citizen (20%), otherwise Regular (0%).
 */
public final class FeeStrategyFactory {

  private FeeStrategyFactory() {
  }

  /**
   * Resolves the fee strategy for the given appointment type and patient on the appointment date.
   */
  public static FeeCalculationStrategy resolve(
      AppointmentType type,
      Patient patient,
      LocalDate appointmentDate) {
    if (type == AppointmentType.FOLLOW_UP) {
      return new FollowUpFeeStrategy();
    }
    if (patient != null && patient.isSeniorCitizen(appointmentDate)) {
      return new SeniorCitizenFeeStrategy();
    }
    return new RegularFeeStrategy();
  }
}
