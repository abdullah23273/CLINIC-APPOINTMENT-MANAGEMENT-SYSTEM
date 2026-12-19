package com.clinic.pattern;

/**
 * Observer notified whenever clinic data affecting dashboard statistics changes.
 */
public interface DashboardObserver {

  void onDashboardDataChanged();
}
