package com.hirehub.service;

import com.hirehub.domain.entity.WorkflowConfiguration;
import com.hirehub.domain.enums.ApplicationStage;
import java.util.List;
import java.util.UUID;

public interface WorkflowConfigurationService {
    List<WorkflowConfiguration> list(UUID companyId);
    WorkflowConfiguration create(UUID companyId, UUID createdBy, String name, List<ApplicationStage> stages);
    WorkflowConfiguration update(UUID id, String name, List<ApplicationStage> stages);
    void delete(UUID id);
    void setDefault(UUID companyId, UUID id);
    void applyConfigurationToJob(UUID jobId, UUID configId);
    void validateStageSequence(List<ApplicationStage> stages);
}
