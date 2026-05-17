package com.hirehub.service;

import com.hirehub.domain.entity.Application;
import com.hirehub.dto.app.DuplicateDetectionResult;

public interface DuplicateCandidateService {
    DuplicateDetectionResult detectDuplicates(Application application);
}
