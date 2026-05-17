package com.hirehub.service;

import com.hirehub.domain.entity.Application;
import com.hirehub.domain.entity.Interview;
import com.hirehub.domain.entity.Offer;
import com.hirehub.domain.entity.User;

public interface EmailService {
    void sendInterviewScheduledToCandidate(Interview interview, Application application, User candidate);
    void sendInterviewScheduledToInterviewer(Interview interview, User interviewer);
    void sendInterviewReminderEmail(Interview interview);
    void sendScorecardRequestEmail(Interview interview, User interviewer);
    void sendRejectionEmail(Application application, User candidate);
    void sendOfferEmail(Offer offer, User candidate);
}
