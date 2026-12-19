package com.clinic.model;

/**
 * Immutable snapshot of live dashboard statistics.
 */
public record DashboardStats(
    int totalPatients,
    int totalDoctors,
    long todayAppointments,
    long pendingAppointments,
    long completedAppointments,
    double monthlyRevenue) {
}
