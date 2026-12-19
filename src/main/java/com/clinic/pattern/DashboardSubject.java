package com.clinic.pattern;

/**
 * Subject interface for registering and notifying dashboard observers.
 */
public interface DashboardSubject {

  void addObserver(DashboardObserver observer);

  void removeObserver(DashboardObserver observer);

  void notifyObservers();
}
