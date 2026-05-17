package com.hirehub.dto.candidate;

import com.hirehub.domain.enums.ApplicationSource;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;

public record SubmitApplicationRequest(
        @Min(0) Integer yearsExperience,
        BigDecimal currentSalary,
        BigDecimal expectedSalary,
        Integer noticePeriodDays,
        ApplicationSource source,
        String coverLetter) {
}
