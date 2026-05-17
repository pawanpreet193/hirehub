package com.hirehub.service.impl;

import com.hirehub.domain.entity.WorkflowConfiguration;
import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.exception.ResourceNotFoundException;
import com.hirehub.exception.WorkflowException;
import com.hirehub.repository.CompanyRepository;
import com.hirehub.repository.JobPostingRepository;
import com.hirehub.repository.UserRepository;
import com.hirehub.repository.WorkflowConfigurationRepository;
import com.hirehub.service.WorkflowConfigurationService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WorkflowConfigurationServiceImpl implements WorkflowConfigurationService {

    private final WorkflowConfigurationRepository repository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final JobPostingRepository jobPostingRepository;

    @Override
    public List<WorkflowConfiguration> list(UUID companyId) {
        return repository.findByCompanyId(companyId);
    }

    @Override
    @Transactional
    public WorkflowConfiguration create(UUID companyId, UUID createdBy, String name, List<ApplicationStage> stages) {
        validateStageSequence(stages);
        return repository.save(WorkflowConfiguration.builder()
                .company(companyRepository.findById(companyId).orElseThrow(() -> new ResourceNotFoundException("Company not found")))
                .createdByUser(userRepository.findById(createdBy).orElse(null))
                .name(name)
                .stages(stages)
                .defaultConfiguration(false)
                .build());
    }

    @Override
    @Transactional
    public WorkflowConfiguration update(UUID id, String name, List<ApplicationStage> stages) {
        validateStageSequence(stages);
        var config = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Workflow not found"));
        config.setName(name);
        config.setStages(stages);
        return repository.save(config);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public void setDefault(UUID companyId, UUID id) {
        repository.findByCompanyId(companyId).forEach(config -> {
            config.setDefaultConfiguration(config.getId().equals(id));
            repository.save(config);
        });
    }

    @Override
    @Transactional
    public void applyConfigurationToJob(UUID jobId, UUID configId) {
        var job = jobPostingRepository.findById(jobId).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        var config = repository.findById(configId).orElseThrow(() -> new ResourceNotFoundException("Workflow not found"));
        job.setWorkflowConfiguration(config);
        jobPostingRepository.save(job);
    }

    @Override
    public void validateStageSequence(List<ApplicationStage> stages) {
        if (stages == null || stages.size() < 2) {
            throw new WorkflowException("A workflow needs at least two stages");
        }
        if (stages.get(0) != ApplicationStage.APPLIED) {
            throw new WorkflowException("A workflow must start with APPLIED");
        }
        ApplicationStage last = stages.get(stages.size() - 1);
        if (last != ApplicationStage.HIRED && last != ApplicationStage.REJECTED) {
            throw new WorkflowException("A workflow must end with HIRED or REJECTED");
        }
        if (stages.stream().distinct().count() != stages.size()) {
            throw new WorkflowException("Workflow stages cannot repeat");
        }
    }
}
