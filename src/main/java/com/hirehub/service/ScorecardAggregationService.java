package com.hirehub.service;

import com.hirehub.dto.scorecard.ScorecardAggregationDto;
import java.util.UUID;

public interface ScorecardAggregationService {
    ScorecardAggregationDto aggregateForApplication(UUID applicationId);
}
