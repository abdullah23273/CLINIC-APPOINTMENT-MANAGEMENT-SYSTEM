package com.clinic.model;

/**
 * Aggregated report metrics for a daily or monthly reporting period.
 */
public record ReportSummary(
    String periodLabel,
    int totalAppointments,
    int completedCount,
    int pendingCount,
    int cancelledCount,
    int missedCount,
    double realizedRevenue,
    double pendingRevenue) {
}
