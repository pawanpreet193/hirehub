package com.hirehub.dto.app;

import com.hirehub.domain.enums.ApplicationStage;
import java.time.Instant;
import java.util.UUID;

public record ApplicationSummaryDto(
        UUID id,
        String candidateName,
        String candidateEmail,
        String candidatePhone,
        String jobTitle,
        UUID jobId,
        ApplicationStage currentStage,
        Instant appliedAt,
        long interviewCount) {
}
