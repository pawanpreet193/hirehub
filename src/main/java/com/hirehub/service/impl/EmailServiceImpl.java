package com.hirehub.service.impl;

import com.hirehub.domain.entity.Application;
import com.hirehub.domain.entity.Interview;
import com.hirehub.domain.entity.Offer;
import com.hirehub.domain.entity.User;
import com.hirehub.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

    @Override
    public void sendInterviewScheduledToCandidate(Interview interview, Application application, User candidate) {
        log.info("Queued interview scheduled email to candidate {}", candidate.getEmail());
    }

    @Override
    public void sendInterviewScheduledToInterviewer(Interview interview, User interviewer) {
        log.info("Queued interview scheduled email to interviewer {}", interviewer.getEmail());
    }

    @Override
    public void sendInterviewReminderEmail(Interview interview) {
        log.info("Queued interview reminder for {}", interview.getId());
    }

    @Override
    public void sendScorecardRequestEmail(Interview interview, User interviewer) {
        log.info("Queued scorecard request to {}", interviewer.getEmail());
    }

    @Override
    public void sendRejectionEmail(Application application, User candidate) {
        log.info("Queued rejection email to {}", candidate.getEmail());
    }

    @Override
    public void sendOfferEmail(Offer offer, User candidate) {
        log.info("Queued offer email to {}", candidate.getEmail());
    }
}
