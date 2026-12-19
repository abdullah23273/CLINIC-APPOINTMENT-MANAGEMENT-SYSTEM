package com.clinic.model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Defines a doctor's weekly working days, daily hours, and slot duration.
 */
public class DoctorAvailability {

  private Set<DayOfWeek> workingDays;
  private LocalTime startTime;
  private LocalTime endTime;
  private int slotDurationMinutes;

  public DoctorAvailability() {
    this.workingDays = EnumSet.of(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY);
    this.startTime = LocalTime.of(9, 0);
    this.endTime = LocalTime.of(17, 0);
    this.slotDurationMinutes = 30;
  }

  public DoctorAvailability(
      Set<DayOfWeek> workingDays,
      LocalTime startTime,
      LocalTime endTime,
      int slotDurationMinutes) {
    this.workingDays = workingDays == null ? EnumSet.noneOf(DayOfWeek.class)
        : EnumSet.copyOf(workingDays);
    this.startTime = startTime;
    this.endTime = endTime;
    this.slotDurationMinutes = slotDurationMinutes;
  }

  public Set<DayOfWeek> getWorkingDays() {
    return workingDays;
  }

  public void setWorkingDays(Set<DayOfWeek> workingDays) {
    this.workingDays = workingDays;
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

  public int getSlotDurationMinutes() {
    return slotDurationMinutes;
  }

  public void setSlotDurationMinutes(int slotDurationMinutes) {
    this.slotDurationMinutes = slotDurationMinutes;
  }

  /**
   * Checks whether the doctor is available for the entire [start, end] interval on the given day.
   */
  public boolean isAvailableOn(DayOfWeek day, LocalTime start, LocalTime end) {
    if (workingDays == null || !workingDays.contains(day)) {
      return false;
    }
    if (startTime == null || endTime == null || start == null || end == null) {
      return false;
    }
    return !start.isBefore(startTime) && !end.isAfter(endTime) && start.isBefore(end);
  }

  /**
   * Generates all slot start times within the configured daily window.
   */
  public List<LocalTime> generateSlots() {
    List<LocalTime> slots = new ArrayList<>();
    if (startTime == null || endTime == null || slotDurationMinutes <= 0) {
      return slots;
    }
    LocalTime current = startTime;
    while (!current.plusMinutes(slotDurationMinutes).isAfter(endTime)) {
      slots.add(current);
      current = current.plusMinutes(slotDurationMinutes);
    }
    return slots;
  }
}
