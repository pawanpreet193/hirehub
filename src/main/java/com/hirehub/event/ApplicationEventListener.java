package com.hirehub.event;

import lombok.extern.slf4j.Slf4j;
import com.hirehub.domain.enums.NotificationType;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApplicationEventListener {

    private final ApplicationRepository applicationRepository;
    private final NotificationService notificationService;

    @Async
    @EventListener
    public void onApplicationStageChanged(ApplicationStageChangedEvent event) {
        log.info("Application {} moved from {} to {}", event.applicationId(), event.fromStage(), event.toStage());
        applicationRepository.findById(event.applicationId()).ifPresent(application -> {
            notificationService.createNotification(
                    application.getCandidate().getId(),
                    "Application stage updated",
                    "Your application for " + application.getJobPosting().getTitle() + " moved to " + event.toStage(),
                    NotificationType.STAGE_CHANGE,
                    application.getId(),
                    "APPLICATION");
            if (application.getRecruiter() != null) {
                notificationService.createNotification(
                        application.getRecruiter().getId(),
                        "Candidate moved stages",
                        application.getCandidate().getFullName() + " moved to " + event.toStage(),
                        NotificationType.STAGE_CHANGE,
                        application.getId(),
                        "APPLICATION");
            }
        });
    }
}
