package com.hirehub.dto.analytics;

public record AnalyticsDto(
        long totalHired,
        double averageTimeToHire,
        double offerAcceptanceRate,
        long activePipelines,
        ChartDataDto hiringFunnel,
        ChartDataDto sourceAnalytics,
        ChartDataDto timeToHireTrend) {
}
