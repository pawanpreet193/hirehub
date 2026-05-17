package com.hirehub.service;

import com.hirehub.domain.entity.Interview;
import com.hirehub.dto.interview.ScheduleInterviewRequest;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface InterviewService {
    List<Interview> list(UUID companyId, UUID userId);
    Interview schedule(ScheduleInterviewRequest request, UUID scheduledBy);
    Interview reschedule(UUID interviewId, Instant scheduledAt);
    void cancel(UUID interviewId, String reason);
    void complete(UUID interviewId);
    List<Interview> availability(UUID interviewerId, Instant start, Instant end);
}
