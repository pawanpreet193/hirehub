package com.hirehub.dto.hr;

import com.hirehub.domain.enums.ExperienceLevel;
import com.hirehub.domain.enums.JobPostingStatus;
import com.hirehub.domain.enums.JobType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record JobPostingDto(
        UUID id,
        String title,
        String department,
        String location,
        JobType jobType,
        ExperienceLevel experienceLevel,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        String currency,
        JobPostingStatus status,
        List<String> skillsRequired,
        long applicationCount,
        Instant postedAt,
        Instant closesAt,
        boolean remote) {
}
