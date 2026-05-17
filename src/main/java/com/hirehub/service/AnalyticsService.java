package com.hirehub.service;

import com.hirehub.dto.analytics.AnalyticsDto;
import java.time.LocalDate;
import java.util.UUID;

public interface AnalyticsService {
    AnalyticsDto dashboard(UUID companyId, LocalDate from, LocalDate to);
    String exportCsv(UUID companyId, LocalDate from, LocalDate to);
}
