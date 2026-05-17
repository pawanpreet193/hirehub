package com.hirehub.dto.scorecard;

import com.hirehub.domain.enums.InterviewRecommendation;
import java.util.Map;

public record ScorecardAggregationDto(
        double overallAverage,
        double technicalAverage,
        double communicationAverage,
        double problemSolvingAverage,
        double cultureFitAverage,
        Map<InterviewRecommendation, Long> recommendationDistribution,
        long submittedCount) {
}
