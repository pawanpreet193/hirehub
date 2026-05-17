package com.hirehub.service;

import com.hirehub.domain.entity.Application;
import com.hirehub.domain.entity.User;
import com.hirehub.domain.enums.ApplicationStage;
import java.util.List;
import java.util.Map;

public interface WorkflowService {
    Map<ApplicationStage, List<ApplicationStage>> defaultTransitions();
    boolean canTransition(ApplicationStage from, ApplicationStage to);
    Application transition(Application application, ApplicationStage newStage, User changedBy, String notes);
}
