package com.hirehub.dto.recruiter;

import com.hirehub.domain.enums.ApplicationStage;
import java.util.Map;

public record RecruiterDashboardDto(
        long assignedJobsCount,
        long applicationsInPipeline,
        long interviewsThisWeek,
        long offersPendingReview,
        Map<String, Map<ApplicationStage, Long>> pipelineByJob) {
}
