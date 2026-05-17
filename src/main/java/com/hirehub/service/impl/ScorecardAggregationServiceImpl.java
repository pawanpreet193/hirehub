package com.hirehub.service.impl;

import com.hirehub.domain.entity.InterviewScorecard;
import com.hirehub.domain.enums.InterviewRecommendation;
import com.hirehub.dto.scorecard.ScorecardAggregationDto;
import com.hirehub.repository.InterviewScorecardRepository;
import com.hirehub.service.ScorecardAggregationService;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ScorecardAggregationServiceImpl implements ScorecardAggregationService {

    private final InterviewScorecardRepository scorecardRepository;

    @Override
    @Transactional(readOnly = true)
    public ScorecardAggregationDto aggregateForApplication(UUID applicationId) {
        var scorecards = scorecardRepository.findByInterviewApplicationId(applicationId);
        Map<InterviewRecommendation, Long> distribution = new EnumMap<>(InterviewRecommendation.class);
        for (InterviewRecommendation recommendation : InterviewRecommendation.values()) {
            distribution.put(recommendation, 0L);
        }
        scorecards.forEach(scorecard -> distribution.merge(scorecard.getRecommendation(), 1L, Long::sum));
        return new ScorecardAggregationDto(
                avg(scorecards.stream().map(InterviewScorecard::getOverallRating).toList()),
                avg(scorecards.stream().map(InterviewScorecard::getTechnicalSkills).toList()),
                avg(scorecards.stream().map(InterviewScorecard::getCommunication).toList()),
                avg(scorecards.stream().map(InterviewScorecard::getProblemSolving).toList()),
                avg(scorecards.stream().map(InterviewScorecard::getCultureFit).toList()),
                distribution,
                scorecards.size());
    }

    private double avg(java.util.List<Integer> values) {
        return values.stream().filter(java.util.Objects::nonNull).mapToInt(Integer::intValue).average().orElse(0);
    }
}
