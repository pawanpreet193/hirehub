package com.hirehub.service;

import com.hirehub.domain.entity.InterviewScorecard;
import com.hirehub.dto.scorecard.SubmitScorecardRequest;
import java.util.Optional;
import java.util.UUID;

public interface ScorecardService {
    Optional<InterviewScorecard> getForInterview(UUID interviewId, UUID interviewerId);
    InterviewScorecard submit(UUID interviewerId, SubmitScorecardRequest request);
}
