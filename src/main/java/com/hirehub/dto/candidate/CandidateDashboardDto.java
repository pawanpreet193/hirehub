package com.hirehub.dto.candidate;

import com.hirehub.dto.app.ApplicationSummaryDto;
import java.util.List;

public record CandidateDashboardDto(
        long activeApplications,
        long interviewsThisWeek,
        long pendingOffers,
        List<ApplicationSummaryDto> applications) {
}
