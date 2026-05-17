package com.hirehub.service;

import com.hirehub.dto.recruiter.CandidateCardDto;
import com.hirehub.dto.recruiter.CandidateProfileDto;
import com.hirehub.dto.recruiter.SearchCandidatesRequest;
import java.util.List;
import java.util.UUID;

public interface CandidateSearchService {
    List<CandidateCardDto> search(UUID recruiterId, String query);
    List<CandidateCardDto> advancedSearch(UUID recruiterId, SearchCandidatesRequest request);
    CandidateProfileDto profile(UUID candidateId);
}
