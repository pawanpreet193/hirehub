package com.hirehub.service.impl;

import com.hirehub.domain.entity.Application;
import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.dto.app.ApplicationDetailDto;
import com.hirehub.dto.app.ApplicationSummaryDto;
import com.hirehub.dto.app.StageHistoryDto;
import com.hirehub.exception.ResourceNotFoundException;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.repository.ApplicationStageHistoryRepository;
import com.hirehub.repository.UserRepository;
import com.hirehub.service.ApplicationManagementService;
import com.hirehub.service.DuplicateCandidateService;
import com.hirehub.service.WorkflowService;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ApplicationManagementServiceImpl implements ApplicationManagementService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationStageHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final WorkflowService workflowService;
    private final DuplicateCandidateService duplicateCandidateService;

    @Override
    @Transactional(readOnly = true)
    public Map<ApplicationStage, List<ApplicationSummaryDto>> listForKanban(UUID companyId, UUID jobId, ApplicationStage stage, UUID recruiterId, Instant from, Instant to) {
        Instant fromDate = from == null ? Instant.EPOCH : from;
        Instant toDate = to == null ? Instant.parse("9999-12-31T23:59:59Z") : to;
        Map<ApplicationStage, List<ApplicationSummaryDto>> grouped = applicationRepository.searchForHr(companyId, jobId, stage, recruiterId, fromDate, toDate)
                .stream()
                .map(this::summary)
                .collect(Collectors.groupingBy(ApplicationSummaryDto::currentStage, () -> new EnumMap<>(ApplicationStage.class), Collectors.toList()));
        for (ApplicationStage applicationStage : ApplicationStage.values()) {
            grouped.putIfAbsent(applicationStage, List.of());
        }
        return grouped;
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationDetailDto getDetail(UUID applicationId) {
        Application application = find(applicationId);
        List<StageHistoryDto> history = historyRepository.findByApplicationIdOrderByCreatedAtAsc(applicationId)
                .stream()
                .map(item -> new StageHistoryDto(
                        item.getFromStage(),
                        item.getToStage(),
                        item.getChangedBy().getFullName(),
                        item.getNotes(),
                        item.getCreatedAt()))
                .toList();
        return new ApplicationDetailDto(
                application.getId(),
                application.getCandidate().getFullName(),
                application.getCandidate().getEmail(),
                application.getCandidate().getPhone(),
                application.getJobPosting().getTitle(),
                application.getCurrentStage(),
                application.getSource() == null ? null : application.getSource().name(),
                application.getCoverLetter(),
                application.getYearsExperience(),
                application.getCreatedAt(),
                history,
                workflowService.defaultTransitions().getOrDefault(application.getCurrentStage(), List.of()),
                duplicateCandidateService.detectDuplicates(application));
    }

    @Override
    @Transactional
    public void moveStage(UUID applicationId, ApplicationStage stage, UUID changedBy, String notes) {
        workflowService.transition(find(applicationId), stage, userRepository.findById(changedBy).orElseThrow(() -> new ResourceNotFoundException("User not found")), notes);
    }

    @Override
    @Transactional
    public void assignRecruiter(UUID applicationId, UUID recruiterId) {
        Application application = find(applicationId);
        application.setRecruiter(userRepository.findById(recruiterId).orElseThrow(() -> new ResourceNotFoundException("Recruiter not found")));
        applicationRepository.save(application);
    }

    @Override
    @Transactional
    public void reject(UUID applicationId, UUID changedBy, String reason) {
        moveStage(applicationId, ApplicationStage.REJECTED, changedBy, reason);
    }

    @Override
    @Transactional
    public void withdraw(UUID applicationId, UUID changedBy, String notes) {
        moveStage(applicationId, ApplicationStage.WITHDRAWN, changedBy, notes);
    }

    private Application find(UUID applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
    }

    private ApplicationSummaryDto summary(Application application) {
        return new ApplicationSummaryDto(
                application.getId(),
                application.getCandidate().getFullName(),
                application.getCandidate().getEmail(),
                application.getCandidate().getPhone(),
                application.getJobPosting().getTitle(),
                application.getJobPosting().getId(),
                application.getCurrentStage(),
                application.getCreatedAt(),
                application.getStageHistory() == null ? 0 : application.getStageHistory().size());
    }
}
