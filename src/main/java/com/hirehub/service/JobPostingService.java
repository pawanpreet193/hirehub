package com.hirehub.service;

import com.hirehub.domain.enums.JobPostingStatus;
import com.hirehub.dto.hr.CreateJobPostingRequest;
import com.hirehub.dto.hr.HrDashboardDto;
import com.hirehub.dto.hr.JobPostingDto;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface JobPostingService {
    HrDashboardDto getHrDashboard(UUID companyId);
    Page<JobPostingDto> listJobs(UUID companyId, JobPostingStatus status, String department, String location, Pageable pageable);
    JobPostingDto getJob(UUID id);
    JobPostingDto createJob(UUID companyId, UUID currentUserId, CreateJobPostingRequest request);
    JobPostingDto updateJob(UUID id, CreateJobPostingRequest request);
    JobPostingDto changeStatus(UUID id, JobPostingStatus status);
    void softDelete(UUID id);
}
