package com.soporte.triage;

public record TriageMetricsSnapshot(
        long totalProcessed,
        long autoRouted,
        long pendingReview,
        long duplicateRequests,
        long humanReviewed,
        double autoRouteRate,
        double reworkRate,
        double falseRoutingRate
) {
}
