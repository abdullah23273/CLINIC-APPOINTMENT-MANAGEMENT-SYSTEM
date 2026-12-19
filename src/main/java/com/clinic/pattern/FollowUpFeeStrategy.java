package com.clinic.pattern;

/**
 * Applies a 30% discount for follow-up appointments.
 */
public class FollowUpFeeStrategy implements FeeCalculationStrategy {

  private static final double DISCOUNT_RATE = 0.30;

  @Override
  public double calculateFee(double baseFee) {
    double safeBase = Math.max(0.0, baseFee);
    return RegularFeeStrategy.roundCurrency(safeBase * (1.0 - DISCOUNT_RATE));
  }

  @Override
  public String getDescription() {
    return "Follow-up (30% discount)";
  }
}
