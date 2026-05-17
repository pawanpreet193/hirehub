package com.hirehub.dto.recruiter;

import java.util.List;
import java.util.UUID;

public record CandidateCardDto(
        UUID id,
        String fullName,
        String email,
        String phone,
        Integer yearsExperience,
        List<String> skills,
        long applicationCount) {
}
