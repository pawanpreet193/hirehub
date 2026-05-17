package com.hirehub.event;

import com.hirehub.domain.enums.ApplicationStage;
import java.util.UUID;

public record ApplicationStageChangedEvent(
        UUID applicationId,
        ApplicationStage fromStage,
        ApplicationStage toStage,
        UUID changedBy,
        String notes) {
}
