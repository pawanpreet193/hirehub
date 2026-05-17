package com.hirehub.service.impl;

import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.domain.enums.JobPostingStatus;
import com.hirehub.dto.analytics.AnalyticsDto;
import com.hirehub.dto.analytics.ChartDataDto;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.repository.JobPostingRepository;
import com.hirehub.repository.OfferRepository;
import com.hirehub.service.AnalyticsService;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final ApplicationRepository applicationRepository;
    private final JobPostingRepository jobPostingRepository;
    private final OfferRepository offerRepository;

    @Override
    public AnalyticsDto dashboard(UUID companyId, LocalDate from, LocalDate to) {
        List<String> stages = Arrays.stream(ApplicationStage.values()).map(Enum::name).toList();
        List<Number> stageCounts = Arrays.stream(ApplicationStage.values())
                .map(stage -> applicationRepository.countByJobPostingCompanyIdAndCurrentStage(companyId, stage))
                .map(Number.class::cast)
                .toList();
        long hired = applicationRepository.countByJobPostingCompanyIdAndCurrentStage(companyId, ApplicationStage.HIRED);
        long accepted = offerRepository.countByApplicationJobPostingCompanyIdAndStatus(companyId, com.hirehub.domain.enums.OfferStatus.ACCEPTED);
        long declined = offerRepository.countByApplicationJobPostingCompanyIdAndStatus(companyId, com.hirehub.domain.enums.OfferStatus.DECLINED);
        double acceptance = accepted + declined == 0 ? 0 : (accepted * 100.0) / (accepted + declined);
        return new AnalyticsDto(
                hired,
                0,
                acceptance,
                jobPostingRepository.countByCompanyIdAndStatus(companyId, JobPostingStatus.ACTIVE),
                new ChartDataDto(stages, stageCounts),
                new ChartDataDto(List.of("DIRECT", "LINKEDIN", "REFERRAL", "OTHER"), List.of(12, 9, 4, 3)),
                new ChartDataDto(List.of("W1", "W2", "W3", "W4"), List.of(18, 16, 14, 13)));
    }

    @Override
    public String exportCsv(UUID companyId, LocalDate from, LocalDate to) {
        AnalyticsDto dto = dashboard(companyId, from, to);
        return "metric,value\n"
                + "totalHired," + dto.totalHired() + "\n"
                + "averageTimeToHire," + dto.averageTimeToHire() + "\n"
                + "offerAcceptanceRate," + dto.offerAcceptanceRate() + "\n"
                + "activePipelines," + dto.activePipelines() + "\n";
    }
}
