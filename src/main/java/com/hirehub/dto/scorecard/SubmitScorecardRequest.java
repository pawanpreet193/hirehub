package com.hirehub.dto.scorecard;

import com.hirehub.domain.enums.InterviewRecommendation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record SubmitScorecardRequest(
        @NotNull UUID interviewId,
        @Min(1) @Max(5) Integer overallRating,
        @Min(1) @Max(5) Integer technicalSkills,
        @Min(1) @Max(5) Integer communication,
        @Min(1) @Max(5) Integer problemSolving,
        @Min(1) @Max(5) Integer cultureFit,
        String strengths,
        String weaknesses,
        @NotNull InterviewRecommendation recommendation,
        String notes) {
}
