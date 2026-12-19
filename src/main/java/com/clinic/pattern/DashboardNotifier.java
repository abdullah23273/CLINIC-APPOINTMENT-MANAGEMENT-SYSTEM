package com.clinic.pattern;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe helper that manages DashboardObserver subscriptions and notifications.
 */
public class DashboardNotifier implements DashboardSubject {

  private final List<DashboardObserver> observers = new CopyOnWriteArrayList<>();

  @Override
  public void addObserver(DashboardObserver observer) {
    if (observer != null && !observers.contains(observer)) {
      observers.add(observer);
    }
  }

  @Override
  public void removeObserver(DashboardObserver observer) {
    observers.remove(observer);
  }

  @Override
  public void notifyObservers() {
    for (DashboardObserver observer : observers) {
      observer.onDashboardDataChanged();
    }
  }
}
