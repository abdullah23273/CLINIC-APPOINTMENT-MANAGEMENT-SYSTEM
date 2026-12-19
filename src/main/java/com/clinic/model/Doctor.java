package com.clinic.model;

/**
 * Represents a doctor with specialization, consultation fee, and availability schedule.
 */
public class Doctor extends Person {

  private String specialization;
  private double consultationFee;
  private DoctorAvailability availability;

  public Doctor() {
    this.availability = new DoctorAvailability();
  }

  public Doctor(
      String id,
      String fullName,
      String phone,
      String email,
      String specialization,
      double consultationFee,
      DoctorAvailability availability) {
    super(id, fullName, phone, email);
    this.specialization = specialization;
    this.consultationFee = consultationFee;
    this.availability = availability == null ? new DoctorAvailability() : availability;
  }

  public String getSpecialization() {
    return specialization;
  }

  public void setSpecialization(String specialization) {
    this.specialization = specialization;
  }

  public double getConsultationFee() {
    return consultationFee;
  }

  public void setConsultationFee(double consultationFee) {
    this.consultationFee = consultationFee;
  }

  public DoctorAvailability getAvailability() {
    return availability;
  }

  public void setAvailability(DoctorAvailability availability) {
    this.availability = availability;
  }
}
