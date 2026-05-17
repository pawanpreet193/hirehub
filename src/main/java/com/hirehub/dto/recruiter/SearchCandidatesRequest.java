package com.hirehub.dto.recruiter;

import com.hirehub.domain.enums.ApplicationSource;
import com.hirehub.domain.enums.ApplicationStage;
import java.util.List;
import java.util.UUID;

public record SearchCandidatesRequest(
        String name,
        String email,
        List<String> skills,
        Integer minExperience,
        Integer maxExperience,
        ApplicationSource source,
        ApplicationStage stage,
        UUID jobId) {
}
