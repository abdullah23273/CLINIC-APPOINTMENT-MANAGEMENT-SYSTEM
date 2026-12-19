package com.clinic.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Represents a scheduled appointment linking a patient and a doctor.
 */
public class Appointment {

  private String id;
  private String patientId;
  private String doctorId;
  private LocalDate date;
  private LocalTime startTime;
  private LocalTime endTime;
  private AppointmentType type;
  private AppointmentStatus status;
  private double feeCharged;
  private String discountApplied;
  private String notes;

  public Appointment() {
    this.status = AppointmentStatus.PENDING;
    this.type = AppointmentType.REGULAR;
  }

  public Appointment(
      String id,
      String patientId,
      String doctorId,
      LocalDate date,
      LocalTime startTime,
      LocalTime endTime,
      AppointmentType type,
      AppointmentStatus status,
      double feeCharged,
      String discountApplied,
      String notes) {
    this.id = id;
    this.patientId = patientId;
    this.doctorId = doctorId;
    this.date = date;
    this.startTime = startTime;
    this.endTime = endTime;
    this.type = type == null ? AppointmentType.REGULAR : type;
    this.status = status == null ? AppointmentStatus.PENDING : status;
    this.feeCharged = feeCharged;
    this.discountApplied = discountApplied;
    this.notes = notes;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getPatientId() {
    return patientId;
  }

  public void setPatientId(String patientId) {
    this.patientId = patientId;
  }

  public String getDoctorId() {
    return doctorId;
  }

  public void setDoctorId(String doctorId) {
    this.doctorId = doctorId;
  }

  public LocalDate getDate() {
    return date;
  }

  public void setDate(LocalDate date) {
    this.date = date;
  }

  public LocalTime getStartTime() {
    return startTime;
  }

  public void setStartTime(LocalTime startTime) {
    this.startTime = startTime;
  }

  public LocalTime getEndTime() {
    return endTime;
  }

  public void setEndTime(LocalTime endTime) {
    this.endTime = endTime;
  }

  public AppointmentType getType() {
    return type;
  }

  public void setType(AppointmentType type) {
    this.type = type;
  }

  public AppointmentStatus getStatus() {
    return status;
  }

  public void setStatus(AppointmentStatus status) {
    this.status = status;
  }

  public double getFeeCharged() {
    return feeCharged;
  }

  public void setFeeCharged(double feeCharged) {
    this.feeCharged = feeCharged;
  }

  public String getDiscountApplied() {
    return discountApplied;
  }

  public void setDiscountApplied(String discountApplied) {
    this.discountApplied = discountApplied;
  }

  public String getNotes() {
    return notes;
  }

  public void setNotes(String notes) {
    this.notes = notes;
  }
}
