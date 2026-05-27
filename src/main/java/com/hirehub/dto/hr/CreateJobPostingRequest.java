package com.hirehub.dto.hr;

import com.hirehub.domain.enums.ExperienceLevel;
import com.hirehub.domain.enums.JobPostingStatus;
import com.hirehub.domain.enums.JobType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record CreateJobPostingRequest(
        @NotBlank String title,
        @NotBlank String department,
        String location,
        @NotNull JobType jobType,
        @NotNull ExperienceLevel experienceLevel,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        String currency,
        JobPostingStatus status,
        String description,
        String requirements,
        String skillsCsv,
        Integer maxApplicants,
        LocalDateTime closesAt,
        UUID hiringManagerId,
        boolean remote) {

    public List<String> skills() {
        if (skillsCsv == null || skillsCsv.isBlank()) {
            return new ArrayList<>();
        }
        return java.util.Arrays.stream(skillsCsv.split(","))
                .map(String::trim)
                .filter(skill -> !skill.isBlank())
                .distinct()
                .toList();
    }
}
