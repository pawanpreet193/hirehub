package com.hirehub.service.impl;

import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.domain.enums.OfferStatus;
import com.hirehub.dto.recruiter.RecruiterDashboardDto;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.repository.InterviewRepository;
import com.hirehub.repository.OfferRepository;
import com.hirehub.service.RecruiterDashboardService;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RecruiterDashboardServiceImpl implements RecruiterDashboardService {

    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final OfferRepository offerRepository;

    @Override
    @Transactional(readOnly = true)
    public RecruiterDashboardDto dashboard(UUID recruiterId) {
        var apps = applicationRepository.findByRecruiterIdOrderByCreatedAtDesc(recruiterId);
        Map<String, Map<ApplicationStage, Long>> matrix = apps.stream()
                .collect(Collectors.groupingBy(app -> app.getJobPosting().getTitle(),
                        Collectors.groupingBy(app -> app.getCurrentStage(), () -> new EnumMap<>(ApplicationStage.class), Collectors.counting())));
        return new RecruiterDashboardDto(
                apps.stream().map(app -> app.getJobPosting().getId()).distinct().count(),
                applicationRepository.countByRecruiterId(recruiterId),
                interviewRepository.countByScheduledByIdAndScheduledAtBetween(recruiterId, Instant.now(), Instant.now().plus(7, ChronoUnit.DAYS)),
                offerRepository.countByApplicationRecruiterIdAndStatus(recruiterId, OfferStatus.DRAFT),
                matrix);
    }
}
