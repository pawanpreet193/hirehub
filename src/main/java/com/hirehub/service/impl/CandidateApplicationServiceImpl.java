package com.hirehub.service.impl;

import com.hirehub.domain.entity.Application;
import com.hirehub.domain.entity.Interview;
import com.hirehub.domain.entity.Offer;
import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.domain.enums.DocumentType;
import com.hirehub.domain.enums.JobPostingStatus;
import com.hirehub.domain.enums.OfferStatus;
import com.hirehub.dto.app.ApplicationDetailDto;
import com.hirehub.dto.app.ApplicationSummaryDto;
import com.hirehub.dto.candidate.CandidateDashboardDto;
import com.hirehub.dto.candidate.SubmitApplicationRequest;
import com.hirehub.dto.hr.JobPostingDto;
import com.hirehub.exception.ResourceNotFoundException;
import com.hirehub.mapper.JobPostingMapper;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.repository.InterviewRepository;
import com.hirehub.repository.JobPostingRepository;
import com.hirehub.repository.OfferRepository;
import com.hirehub.repository.UserRepository;
import com.hirehub.service.ApplicationManagementService;
import com.hirehub.service.CandidateApplicationService;
import com.hirehub.service.DocumentService;
import com.hirehub.service.DuplicateCandidateService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class CandidateApplicationServiceImpl implements CandidateApplicationService {

    private final UserRepository userRepository;
    private final JobPostingRepository jobPostingRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final OfferRepository offerRepository;
    private final DocumentService documentService;
    private final DuplicateCandidateService duplicateCandidateService;
    private final JobPostingMapper jobPostingMapper;
    private final ApplicationManagementService applicationManagementService;

    @Override
    @Transactional(readOnly = true)
    public CandidateDashboardDto dashboard(UUID candidateId) {
        var applications = myApplications(candidateId);
        return new CandidateDashboardDto(
                applications.stream().filter(app -> app.currentStage() != ApplicationStage.REJECTED && app.currentStage() != ApplicationStage.WITHDRAWN).count(),
                0,
                offerRepository.countByApplicationCandidateIdAndStatus(candidateId, OfferStatus.SENT),
                applications);
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobPostingDto> browseJobs(String q) {
        return jobPostingRepository.browseActive(q == null || q.isBlank() ? null : q).stream().map(jobPostingMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public JobPostingDto getJob(UUID jobId) {
        return jobPostingMapper.toDto(jobPostingRepository.findById(jobId).orElseThrow(() -> new ResourceNotFoundException("Job not found")));
    }

    @Override
    @Transactional
    public void submitApplication(UUID candidateId, UUID jobId, SubmitApplicationRequest request, MultipartFile resume) {
        if (applicationRepository.existsByJobPostingIdAndCandidateId(jobId, candidateId)) {
            throw new IllegalArgumentException("You already applied to this job");
        }
        var candidate = userRepository.findById(candidateId).orElseThrow(() -> new ResourceNotFoundException("Candidate not found"));
        var job = jobPostingRepository.findById(jobId).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (job.getStatus() != JobPostingStatus.ACTIVE) {
            throw new IllegalArgumentException("This job is not accepting applications");
        }
        Application application = applicationRepository.save(Application.builder()
                .candidate(candidate)
                .jobPosting(job)
                .currentStage(ApplicationStage.APPLIED)
                .coverLetter(request.coverLetter())
                .yearsExperience(request.yearsExperience())
                .currentSalary(request.currentSalary())
                .expectedSalary(request.expectedSalary())
                .noticePeriodDays(request.noticePeriodDays())
                .source(request.source())
                .build());
        if (resume != null && !resume.isEmpty()) {
            documentService.store(candidate, application, resume, DocumentType.RESUME);
        }
        duplicateCandidateService.detectDuplicates(application);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationSummaryDto> myApplications(UUID candidateId) {
        return applicationRepository.findByCandidateIdOrderByCreatedAtDesc(candidateId).stream().map(this::summary).toList();
    }

    @Override
    public ApplicationDetailDto applicationDetail(UUID applicationId) {
        return applicationManagementService.getDetail(applicationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Interview> myInterviews(UUID candidateId) {
        return interviewRepository.findForCandidate(candidateId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Offer> myOffers(UUID candidateId) {
        return offerRepository.findForCandidate(candidateId);
    }

    @Override
    @Transactional(readOnly = true)
    public Offer offerDetail(UUID candidateId, UUID offerId) {
        return offerRepository.findForCandidateById(candidateId, offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found"));
    }

    @Override
    @Transactional
    public void acceptOffer(UUID candidateId, UUID offerId) {
        var offer = offerRepository.findForCandidateById(candidateId, offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found"));
        offer.setStatus(OfferStatus.ACCEPTED);
        offerRepository.save(offer);
    }

    @Override
    @Transactional
    public void declineOffer(UUID candidateId, UUID offerId, String reason) {
        var offer = offerRepository.findForCandidateById(candidateId, offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found"));
        offer.setStatus(OfferStatus.DECLINED);
        offer.setCandidateNotes(reason);
        offerRepository.save(offer);
    }

    private ApplicationSummaryDto summary(Application application) {
        return new ApplicationSummaryDto(application.getId(), application.getCandidate().getFullName(), application.getCandidate().getEmail(), application.getCandidate().getPhone(), application.getJobPosting().getTitle(), application.getJobPosting().getId(), application.getCurrentStage(), application.getCreatedAt(), 0);
    }
}
