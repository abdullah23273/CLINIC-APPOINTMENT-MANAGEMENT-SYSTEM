package com.clinic.pattern;

/**
 * Applies a 20% discount for senior citizen patients (age 60 or older).
 */
public class SeniorCitizenFeeStrategy implements FeeCalculationStrategy {

  private static final double DISCOUNT_RATE = 0.20;

  @Override
  public double calculateFee(double baseFee) {
    double safeBase = Math.max(0.0, baseFee);
    return RegularFeeStrategy.roundCurrency(safeBase * (1.0 - DISCOUNT_RATE));
  }

  @Override
  public String getDescription() {
    return "Senior Citizen (20% discount)";
  }
}
