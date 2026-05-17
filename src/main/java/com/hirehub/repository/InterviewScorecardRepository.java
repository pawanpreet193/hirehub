package com.hirehub.repository;

import com.hirehub.domain.entity.InterviewScorecard;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterviewScorecardRepository extends JpaRepository<InterviewScorecard, UUID> {
    Optional<InterviewScorecard> findByInterviewIdAndInterviewerId(UUID interviewId, UUID interviewerId);
    List<InterviewScorecard> findByInterviewApplicationId(UUID applicationId);
    boolean existsByInterviewIdAndInterviewerId(UUID interviewId, UUID interviewerId);
}
