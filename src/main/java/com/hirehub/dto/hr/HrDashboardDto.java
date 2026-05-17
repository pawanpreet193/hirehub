package com.hirehub.dto.hr;

import com.hirehub.domain.enums.ApplicationStage;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record HrDashboardDto(
        long activeJobs,
        long applicationsToday,
        long applicationsThisWeek,
        long pendingOffers,
        BigDecimal averageTimeToHireDays,
        Map<ApplicationStage, Long> stageFunnelCounts,
        List<String> recentActivity,
        List<JobPostingDto> topOpenPositions) {
}
