package com.hirehub.dto.app;

import java.util.List;

public record DuplicateDetectionResult(
        boolean duplicate,
        String confidence,
        List<ApplicationSummaryDto> matchingApplications,
        List<String> matchReasons) {

    public static DuplicateDetectionResult none() {
        return new DuplicateDetectionResult(false, "LOW", List.of(), List.of());
    }
}
