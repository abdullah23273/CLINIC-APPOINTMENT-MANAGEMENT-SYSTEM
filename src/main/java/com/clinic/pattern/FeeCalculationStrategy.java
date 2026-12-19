package com.clinic.pattern;

/**
 * Strategy interface for calculating consultation fees with applicable discounts.
 */
public interface FeeCalculationStrategy {

  double calculateFee(double baseFee);

  String getDescription();
}
