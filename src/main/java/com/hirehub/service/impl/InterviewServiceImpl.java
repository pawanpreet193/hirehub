package com.hirehub.service.impl;

import com.hirehub.domain.entity.Interview;
import com.hirehub.domain.entity.InterviewInterviewer;
import com.hirehub.domain.entity.InterviewInterviewerId;
import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.domain.enums.InterviewStatus;
import com.hirehub.dto.interview.ScheduleInterviewRequest;
import com.hirehub.exception.ResourceNotFoundException;
import com.hirehub.exception.WorkflowException;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.repository.InterviewInterviewerRepository;
import com.hirehub.repository.InterviewRepository;
import com.hirehub.repository.UserRepository;
import com.hirehub.service.EmailService;
import com.hirehub.service.InterviewService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InterviewServiceImpl implements InterviewService {

    private final InterviewRepository interviewRepository;
    private final InterviewInterviewerRepository interviewInterviewerRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Override
    @Transactional(readOnly = true)
    public List<Interview> list(UUID companyId, UUID userId) {
        return interviewRepository.findForCompany(companyId);
    }

    @Override
    @Transactional
    public Interview schedule(ScheduleInterviewRequest request, UUID scheduledBy) {
        var application = applicationRepository.findById(request.applicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (application.getCurrentStage() == ApplicationStage.APPLIED || application.getCurrentStage() == ApplicationStage.REJECTED) {
            throw new WorkflowException("Application is not ready for interview scheduling");
        }
        var scheduler = userRepository.findById(scheduledBy).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Interview interview = Interview.builder()
                .application(application)
                .scheduledBy(scheduler)
                .interviewType(request.interviewType())
                .scheduledAt(request.scheduledAt())
                .durationMinutes(request.durationMinutes())
                .locationOrLink(request.locationOrLink())
                .notes(request.notes())
                .meetingLink(request.locationOrLink())
                .status(InterviewStatus.SCHEDULED)
                .build();
        Interview saved = interviewRepository.save(interview);
        for (UUID interviewerId : request.interviewerIds()) {
            var interviewer = userRepository.findById(interviewerId).orElseThrow(() -> new ResourceNotFoundException("Interviewer not found"));
            interviewInterviewerRepository.save(InterviewInterviewer.builder()
                    .id(new InterviewInterviewerId(saved.getId(), interviewer.getId()))
                    .interview(saved)
                    .user(interviewer)
                    .lead(false)
                    .build());
            emailService.sendInterviewScheduledToInterviewer(saved, interviewer);
        }
        emailService.sendInterviewScheduledToCandidate(saved, application, application.getCandidate());
        return saved;
    }

    @Override
    @Transactional
    public Interview reschedule(UUID interviewId, Instant scheduledAt) {
        Interview interview = find(interviewId);
        interview.setScheduledAt(scheduledAt);
        interview.setStatus(InterviewStatus.RESCHEDULED);
        return interviewRepository.save(interview);
    }

    @Override
    @Transactional
    public void cancel(UUID interviewId, String reason) {
        Interview interview = find(interviewId);
        interview.setStatus(InterviewStatus.CANCELLED);
        interview.setNotes((interview.getNotes() == null ? "" : interview.getNotes() + "\n") + "Cancelled: " + reason);
        interviewRepository.save(interview);
    }

    @Override
    @Transactional
    public void complete(UUID interviewId) {
        Interview interview = find(interviewId);
        interview.setStatus(InterviewStatus.COMPLETED);
        interviewRepository.save(interview);
        interview.getInterviewers().forEach(assignment -> emailService.sendScorecardRequestEmail(interview, assignment.getUser()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Interview> availability(UUID interviewerId, Instant start, Instant end) {
        return interviewRepository.findAvailability(interviewerId, start, end);
    }

    private Interview find(UUID id) {
        return interviewRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Interview not found"));
    }
}
