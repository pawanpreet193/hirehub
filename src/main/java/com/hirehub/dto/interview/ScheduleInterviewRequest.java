package com.hirehub.dto.interview;

import com.hirehub.domain.enums.InterviewType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ScheduleInterviewRequest(
        @NotNull UUID applicationId,
        @NotNull InterviewType interviewType,
        @Future @NotNull Instant scheduledAt,
        @NotNull Integer durationMinutes,
        @NotEmpty List<UUID> interviewerIds,
        String locationOrLink,
        String notes) {
}
