package com.hirehub.dto.app;

import com.hirehub.domain.enums.ApplicationStage;
import java.time.Instant;

public record StageHistoryDto(
        ApplicationStage fromStage,
        ApplicationStage toStage,
        String changedBy,
        String notes,
        Instant createdAt) {
}
