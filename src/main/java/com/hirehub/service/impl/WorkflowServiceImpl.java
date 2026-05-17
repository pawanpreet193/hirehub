package com.hirehub.service.impl;

import com.hirehub.domain.entity.Application;
import com.hirehub.domain.entity.ApplicationStageHistory;
import com.hirehub.domain.entity.User;
import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.event.ApplicationStageChangedEvent;
import com.hirehub.exception.WorkflowException;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.repository.ApplicationStageHistoryRepository;
import com.hirehub.service.WorkflowService;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WorkflowServiceImpl implements WorkflowService {

    private static final Map<ApplicationStage, List<ApplicationStage>> TRANSITIONS = buildTransitions();

    private final ApplicationRepository applicationRepository;
    private final ApplicationStageHistoryRepository stageHistoryRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public Map<ApplicationStage, List<ApplicationStage>> defaultTransitions() {
        return TRANSITIONS;
    }

    @Override
    public boolean canTransition(ApplicationStage from, ApplicationStage to) {
        if (to == ApplicationStage.WITHDRAWN) {
            return true;
        }
        return TRANSITIONS.getOrDefault(from, List.of()).contains(to);
    }

    @Override
    @Transactional
    public Application transition(Application application, ApplicationStage newStage, User changedBy, String notes) {
        ApplicationStage currentStage = application.getCurrentStage();
        if (!canTransitionForApplication(application, currentStage, newStage)) {
            throw new WorkflowException("Invalid transition from " + currentStage + " to " + newStage);
        }

        application.setCurrentStage(newStage);
        Application saved = applicationRepository.save(application);
        stageHistoryRepository.save(ApplicationStageHistory.builder()
                .application(saved)
                .fromStage(currentStage)
                .toStage(newStage)
                .changedBy(changedBy)
                .notes(notes)
                .build());
        eventPublisher.publishEvent(new ApplicationStageChangedEvent(
                saved.getId(),
                currentStage,
                newStage,
                changedBy.getId(),
                notes));
        return saved;
    }

    private boolean canTransitionForApplication(Application application, ApplicationStage from, ApplicationStage to) {
        if (to == ApplicationStage.WITHDRAWN) {
            return true;
        }
        if (application.getJobPosting() == null) {
            return canTransition(from, to);
        }
        var config = application.getJobPosting().getWorkflowConfiguration();
        if (config == null || config.getStages() == null || config.getStages().isEmpty()) {
            return canTransition(from, to);
        }
        List<ApplicationStage> stages = config.getStages();
        int fromIndex = stages.indexOf(from);
        return fromIndex >= 0 && fromIndex + 1 < stages.size() && stages.get(fromIndex + 1) == to;
    }

    private static Map<ApplicationStage, List<ApplicationStage>> buildTransitions() {
        Map<ApplicationStage, List<ApplicationStage>> transitions = new EnumMap<>(ApplicationStage.class);
        transitions.put(ApplicationStage.APPLIED, List.of(ApplicationStage.SCREENING, ApplicationStage.REJECTED));
        transitions.put(ApplicationStage.SCREENING, List.of(ApplicationStage.TECHNICAL_ROUND_1, ApplicationStage.REJECTED));
        transitions.put(ApplicationStage.TECHNICAL_ROUND_1, List.of(ApplicationStage.TECHNICAL_ROUND_2, ApplicationStage.HR_INTERVIEW, ApplicationStage.REJECTED));
        transitions.put(ApplicationStage.TECHNICAL_ROUND_2, List.of(ApplicationStage.HR_INTERVIEW, ApplicationStage.REJECTED));
        transitions.put(ApplicationStage.HR_INTERVIEW, List.of(ApplicationStage.OFFER_GENERATED, ApplicationStage.REJECTED));
        transitions.put(ApplicationStage.OFFER_GENERATED, List.of(ApplicationStage.OFFER_ACCEPTED, ApplicationStage.OFFER_REJECTED));
        transitions.put(ApplicationStage.OFFER_ACCEPTED, List.of(ApplicationStage.HIRED));
        transitions.put(ApplicationStage.OFFER_REJECTED, List.of());
        transitions.put(ApplicationStage.REJECTED, List.of());
        transitions.put(ApplicationStage.WITHDRAWN, List.of());
        transitions.put(ApplicationStage.HIRED, List.of());
        return Map.copyOf(transitions);
    }
}
