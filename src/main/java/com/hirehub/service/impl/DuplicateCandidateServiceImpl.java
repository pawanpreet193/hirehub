package com.hirehub.service.impl;

import com.hirehub.domain.entity.Application;
import com.hirehub.dto.app.ApplicationSummaryDto;
import com.hirehub.dto.app.DuplicateDetectionResult;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.service.DuplicateCandidateService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DuplicateCandidateServiceImpl implements DuplicateCandidateService {

    private final ApplicationRepository applicationRepository;

    @Override
    @Transactional(readOnly = true)
    public DuplicateDetectionResult detectDuplicates(Application application) {
        var companyId = application.getJobPosting().getCompany().getId();
        var candidate = application.getCandidate();
        List<ApplicationSummaryDto> matches = applicationRepository
                .findPotentialDuplicates(companyId, application.getId(), candidate.getEmail(), candidate.getPhone())
                .stream()
                .map(match -> new ApplicationSummaryDto(
                        match.getId(),
                        match.getCandidate().getFullName(),
                        match.getCandidate().getEmail(),
                        match.getCandidate().getPhone(),
                        match.getJobPosting().getTitle(),
                        match.getJobPosting().getId(),
                        match.getCurrentStage(),
                        match.getCreatedAt(),
                        match.getStageHistory() == null ? 0 : match.getStageHistory().size()))
                .toList();
        if (matches.isEmpty()) {
            return DuplicateDetectionResult.none();
        }
        return new DuplicateDetectionResult(true, "HIGH", matches, List.of("Same email or phone within this company"));
    }
}
