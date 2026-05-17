package com.hirehub.service.impl;

import com.hirehub.domain.entity.InterviewScorecard;
import com.hirehub.domain.entity.InterviewInterviewerId;
import com.hirehub.domain.enums.InterviewStatus;
import com.hirehub.dto.scorecard.SubmitScorecardRequest;
import com.hirehub.exception.ResourceNotFoundException;
import com.hirehub.exception.WorkflowException;
import com.hirehub.repository.InterviewInterviewerRepository;
import com.hirehub.repository.InterviewRepository;
import com.hirehub.repository.InterviewScorecardRepository;
import com.hirehub.repository.UserRepository;
import com.hirehub.service.ScorecardService;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ScorecardServiceImpl implements ScorecardService {

    private final InterviewRepository interviewRepository;
    private final InterviewInterviewerRepository interviewerRepository;
    private final InterviewScorecardRepository scorecardRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<InterviewScorecard> getForInterview(UUID interviewId, UUID interviewerId) {
        return scorecardRepository.findByInterviewIdAndInterviewerId(interviewId, interviewerId);
    }

    @Override
    @Transactional
    public InterviewScorecard submit(UUID interviewerId, SubmitScorecardRequest request) {
        var interview = interviewRepository.findById(request.interviewId()).orElseThrow(() -> new ResourceNotFoundException("Interview not found"));
        if (!interviewerRepository.existsById(new InterviewInterviewerId(request.interviewId(), interviewerId))) {
            throw new WorkflowException("Only assigned interviewers can submit this scorecard");
        }
        if (interview.getStatus() != InterviewStatus.COMPLETED) {
            throw new WorkflowException("Scorecards can only be submitted after the interview is completed");
        }
        if (scorecardRepository.existsByInterviewIdAndInterviewerId(request.interviewId(), interviewerId)) {
            throw new WorkflowException("Scorecard already submitted");
        }
        var interviewer = userRepository.findById(interviewerId).orElseThrow(() -> new ResourceNotFoundException("Interviewer not found"));
        return scorecardRepository.save(InterviewScorecard.builder()
                .interview(interview)
                .interviewer(interviewer)
                .overallRating(request.overallRating())
                .technicalSkills(request.technicalSkills())
                .communication(request.communication())
                .problemSolving(request.problemSolving())
                .cultureFit(request.cultureFit())
                .strengths(request.strengths())
                .weaknesses(request.weaknesses())
                .recommendation(request.recommendation())
                .notes(request.notes())
                .submittedAt(Instant.now())
                .build());
    }
}
