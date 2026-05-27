package com.hirehub.service.impl;

import com.hirehub.domain.entity.Company;
import com.hirehub.domain.entity.JobPosting;
import com.hirehub.domain.entity.User;
import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.domain.enums.JobPostingStatus;
import com.hirehub.domain.enums.OfferStatus;
import com.hirehub.dto.hr.CreateJobPostingRequest;
import com.hirehub.dto.hr.HrDashboardDto;
import com.hirehub.dto.hr.JobPostingDto;
import com.hirehub.exception.ResourceNotFoundException;
import com.hirehub.mapper.JobPostingMapper;
import com.hirehub.repository.ApplicationRepository;
import com.hirehub.repository.CompanyRepository;
import com.hirehub.repository.JobPostingRepository;
import com.hirehub.repository.OfferRepository;
import com.hirehub.repository.UserRepository;
import com.hirehub.service.JobPostingService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class JobPostingServiceImpl implements JobPostingService {

    private final JobPostingRepository jobPostingRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final OfferRepository offerRepository;
    private final JobPostingMapper jobPostingMapper;

    @Override
    @Transactional(readOnly = true)
    public HrDashboardDto getHrDashboard(UUID companyId) {
        Instant now = Instant.now();
        Instant today = LocalDate.now(ZoneOffset.UTC).atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant week = LocalDate.now(ZoneOffset.UTC).minusDays(7).atStartOfDay().toInstant(ZoneOffset.UTC);
        Map<ApplicationStage, Long> funnel = new EnumMap<>(ApplicationStage.class);
        for (ApplicationStage stage : ApplicationStage.values()) {
            funnel.put(stage, 0L);
        }
        applicationRepository.countByStageForCompany(companyId)
                .forEach(row -> funnel.put((ApplicationStage) row[0], (Long) row[1]));
        List<JobPostingDto> topJobs = jobPostingRepository.searchForHr(companyId, JobPostingStatus.ACTIVE, null, null, PageRequest.of(0, 5))
                .map(jobPostingMapper::toDto)
                .toList();
        return new HrDashboardDto(
                jobPostingRepository.countByCompanyIdAndStatus(companyId, JobPostingStatus.ACTIVE),
                applicationRepository.countByJobPostingCompanyIdAndCreatedAtBetween(companyId, today, now),
                applicationRepository.countByJobPostingCompanyIdAndCreatedAtBetween(companyId, week, now),
                offerRepository.countByApplicationJobPostingCompanyIdAndStatus(companyId, OfferStatus.DRAFT),
                BigDecimal.ZERO,
                funnel,
                List.of("New applications are flowing into active pipelines", "Offer queue ready for HR review"),
                topJobs);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JobPostingDto> listJobs(UUID companyId, JobPostingStatus status, String department, String location, Pageable pageable) {
        return jobPostingRepository.searchForHr(companyId, status, blankToNull(department), blankToNull(location), pageable)
                .map(jobPostingMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public JobPostingDto getJob(UUID id) {
        return jobPostingMapper.toDto(findJob(id));
    }

    @Override
    @Transactional
    public JobPostingDto createJob(UUID companyId, UUID currentUserId, CreateJobPostingRequest request) {
        validate(request);
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        User creator = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        JobPosting job = new JobPosting();
        job.setCompany(company);
        job.setCreatedByUser(creator);
        apply(job, request);
        if (job.getStatus() == JobPostingStatus.ACTIVE && job.getPostedAt() == null) {
            job.setPostedAt(Instant.now());
        }
        return jobPostingMapper.toDto(jobPostingRepository.save(job));
    }

    @Override
    @Transactional
    public JobPostingDto updateJob(UUID id, CreateJobPostingRequest request) {
        validate(request);
        JobPosting job = findJob(id);
        apply(job, request);
        return jobPostingMapper.toDto(jobPostingRepository.save(job));
    }

    @Override
    @Transactional
    public JobPostingDto changeStatus(UUID id, JobPostingStatus status) {
        JobPosting job = findJob(id);
        job.setStatus(status);
        if (status == JobPostingStatus.ACTIVE && job.getPostedAt() == null) {
            job.setPostedAt(Instant.now());
        }
        return jobPostingMapper.toDto(jobPostingRepository.save(job));
    }

    @Override
    @Transactional
    public void softDelete(UUID id) {
        JobPosting job = findJob(id);
        job.setStatus(JobPostingStatus.CLOSED);
        jobPostingRepository.save(job);
    }

    private void apply(JobPosting job, CreateJobPostingRequest request) {
        job.setTitle(request.title());
        job.setDepartment(request.department());
        job.setLocation(request.location());
        job.setJobType(request.jobType());
        job.setExperienceLevel(request.experienceLevel());
        job.setSalaryMin(request.salaryMin());
        job.setSalaryMax(request.salaryMax());
        job.setCurrency(request.currency() == null || request.currency().isBlank() ? "USD" : request.currency().trim().toUpperCase());
        job.setStatus(request.status() == null ? JobPostingStatus.DRAFT : request.status());
        job.setDescription(request.description());
        job.setRequirements(request.requirements());
        job.setSkillsRequired(request.skills());
        job.setMaxApplicants(request.maxApplicants());
        job.setClosesAt(toInstant(request.closesAt()));
        job.setRemote(request.remote());
        if (request.hiringManagerId() != null) {
            job.setHiringManager(userRepository.findById(request.hiringManagerId()).orElse(null));
        }
    }

    private void validate(CreateJobPostingRequest request) {
        Instant closesAt = toInstant(request.closesAt());
        if (closesAt != null && closesAt.isBefore(Instant.now())) {
            throw new IllegalArgumentException("Closing date must be in the future");
        }
        if (request.salaryMin() != null && request.salaryMax() != null && request.salaryMin().compareTo(request.salaryMax()) > 0) {
            throw new IllegalArgumentException("Salary minimum cannot exceed salary maximum");
        }
    }

    private JobPosting findJob(UUID id) {
        return jobPostingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found"));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private Instant toInstant(LocalDateTime value) {
        return value == null ? null : value.atZone(ZoneId.systemDefault()).toInstant();
    }
}
