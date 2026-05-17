package com.hirehub.dto.recruiter;

import com.hirehub.dto.app.ApplicationSummaryDto;
import java.util.List;
import java.util.UUID;

public record CandidateProfileDto(
        UUID id,
        String fullName,
        String email,
        String phone,
        List<String> skills,
        List<ApplicationSummaryDto> applications) {
}
