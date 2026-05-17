package com.hirehub.service;

import com.hirehub.dto.app.ApplicationDetailDto;
import com.hirehub.dto.app.ApplicationSummaryDto;
import com.hirehub.dto.candidate.CandidateDashboardDto;
import com.hirehub.dto.candidate.SubmitApplicationRequest;
import com.hirehub.dto.hr.JobPostingDto;
import java.util.List;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

public interface CandidateApplicationService {
    CandidateDashboardDto dashboard(UUID candidateId);
    List<JobPostingDto> browseJobs(String q);
    JobPostingDto getJob(UUID jobId);
    void submitApplication(UUID candidateId, UUID jobId, SubmitApplicationRequest request, MultipartFile resume);
    List<ApplicationSummaryDto> myApplications(UUID candidateId);
    ApplicationDetailDto applicationDetail(UUID applicationId);
    void acceptOffer(UUID candidateId, UUID offerId);
    void declineOffer(UUID candidateId, UUID offerId, String reason);
}
