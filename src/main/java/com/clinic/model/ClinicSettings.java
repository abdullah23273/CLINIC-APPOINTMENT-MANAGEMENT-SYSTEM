package com.clinic.model;

/**
 * Persistent application settings for the clinic.
 */
public class ClinicSettings {

  private String clinicName;
  private int defaultSlotMinutes;
  private String currencySymbol;

  public ClinicSettings() {
    this.clinicName = "CarePlus Medical Clinic";
    this.defaultSlotMinutes = 30;
    this.currencySymbol = "PKR ";
  }

  public ClinicSettings(String clinicName, int defaultSlotMinutes, String currencySymbol) {
    this.clinicName = clinicName;
    this.defaultSlotMinutes = defaultSlotMinutes;
    this.currencySymbol = currencySymbol;
  }

  public String getClinicName() {
    return clinicName;
  }

  public void setClinicName(String clinicName) {
    this.clinicName = clinicName;
  }

  public int getDefaultSlotMinutes() {
    return defaultSlotMinutes;
  }

  public void setDefaultSlotMinutes(int defaultSlotMinutes) {
    this.defaultSlotMinutes = defaultSlotMinutes;
  }

  public String getCurrencySymbol() {
    return currencySymbol;
  }

  public void setCurrencySymbol(String currencySymbol) {
    this.currencySymbol = currencySymbol;
  }
}
