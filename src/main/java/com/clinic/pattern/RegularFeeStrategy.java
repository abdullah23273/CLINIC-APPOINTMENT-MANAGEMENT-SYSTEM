package com.clinic.pattern;

/**
 * Standard consultation fee with no discount applied.
 */
public class RegularFeeStrategy implements FeeCalculationStrategy {

  @Override
  public double calculateFee(double baseFee) {
    return roundCurrency(Math.max(0.0, baseFee));
  }

  @Override
  public String getDescription() {
    return "Regular (0% discount)";
  }

  static double roundCurrency(double amount) {
    return Math.round(amount * 100.0) / 100.0;
  }
}
