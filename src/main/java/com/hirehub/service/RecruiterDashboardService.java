package com.hirehub.service;

import com.hirehub.dto.recruiter.RecruiterDashboardDto;
import java.util.UUID;

public interface RecruiterDashboardService {
    RecruiterDashboardDto dashboard(UUID recruiterId);
}
