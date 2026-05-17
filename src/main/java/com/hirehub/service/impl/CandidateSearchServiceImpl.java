package com.hirehub.service.impl;

import com.hirehub.domain.entity.Application;
import com.hirehub.dto.app.ApplicationSummaryDto;
import com.hirehub.dto.recruiter.CandidateCardDto;
import com.hirehub.dto.recruiter.CandidateProfileDto;
import com.hirehub.dto.recruiter.SearchCandidatesRequest;
import com.hirehub.exception.ResourceNotFoundException;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.repository.UserRepository;
import com.hirehub.service.CandidateSearchService;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CandidateSearchServiceImpl implements CandidateSearchService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CandidateCardDto> search(UUID recruiterId, String query) {
        String q = query == null ? "" : query;
        return applicationRepository.searchRecruiterCandidates(recruiterId, q).stream()
                .collect(Collectors.groupingBy(Application::getCandidate))
                .entrySet()
                .stream()
                .map(entry -> {
                    var apps = entry.getValue();
                    var skills = apps.stream()
                            .flatMap(app -> app.getJobPosting().getSkillsRequired().stream())
                            .distinct()
                            .limit(6)
                            .toList();
                    Integer years = apps.stream().map(Application::getYearsExperience).filter(java.util.Objects::nonNull).max(Integer::compareTo).orElse(null);
                    return new CandidateCardDto(entry.getKey().getId(), entry.getKey().getFullName(), entry.getKey().getEmail(), entry.getKey().getPhone(), years, skills, apps.size());
                })
                .sorted(Comparator.comparing(CandidateCardDto::fullName))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CandidateCardDto> advancedSearch(UUID recruiterId, SearchCandidatesRequest request) {
        String q = request == null ? "" : java.util.stream.Stream.of(request.name(), request.email())
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .orElse("");
        return search(recruiterId, q).stream()
                .filter(candidate -> request == null || request.minExperience() == null || (candidate.yearsExperience() != null && candidate.yearsExperience() >= request.minExperience()))
                .filter(candidate -> request == null || request.maxExperience() == null || (candidate.yearsExperience() != null && candidate.yearsExperience() <= request.maxExperience()))
                .filter(candidate -> request == null || request.skills() == null || request.skills().isEmpty() || candidate.skills().containsAll(request.skills()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateProfileDto profile(UUID candidateId) {
        var candidate = userRepository.findById(candidateId).orElseThrow(() -> new ResourceNotFoundException("Candidate not found"));
        List<Application> applications = applicationRepository.findByCandidateIdOrderByCreatedAtDesc(candidateId);
        List<String> skills = applications.stream().flatMap(app -> app.getJobPosting().getSkillsRequired().stream()).distinct().toList();
        return new CandidateProfileDto(candidate.getId(), candidate.getFullName(), candidate.getEmail(), candidate.getPhone(), skills,
                applications.stream().map(this::summary).toList());
    }

    private ApplicationSummaryDto summary(Application application) {
        return new ApplicationSummaryDto(application.getId(), application.getCandidate().getFullName(), application.getCandidate().getEmail(), application.getCandidate().getPhone(), application.getJobPosting().getTitle(), application.getJobPosting().getId(), application.getCurrentStage(), application.getCreatedAt(), 0);
    }
}
