package com.hirehub.dto.app;

import com.hirehub.domain.enums.ApplicationStage;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ApplicationDetailDto(
        UUID id,
        String candidateName,
        String candidateEmail,
        String candidatePhone,
        String jobTitle,
        ApplicationStage currentStage,
        String source,
        String coverLetter,
        Integer yearsExperience,
        Instant appliedAt,
        List<StageHistoryDto> history,
        List<ApplicationStage> allowedNextStages,
        DuplicateDetectionResult duplicates) {
}
