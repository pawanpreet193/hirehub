package com.hirehub.service;

import com.hirehub.domain.enums.ApplicationStage;
import com.hirehub.dto.app.ApplicationDetailDto;
import com.hirehub.dto.app.ApplicationSummaryDto;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ApplicationManagementService {
    Map<ApplicationStage, List<ApplicationSummaryDto>> listForKanban(UUID companyId, UUID jobId, ApplicationStage stage, UUID recruiterId, Instant from, Instant to);
    ApplicationDetailDto getDetail(UUID applicationId);
    void moveStage(UUID applicationId, ApplicationStage stage, UUID changedBy, String notes);
    void assignRecruiter(UUID applicationId, UUID recruiterId);
    void reject(UUID applicationId, UUID changedBy, String reason);
    void withdraw(UUID applicationId, UUID changedBy, String notes);
}
