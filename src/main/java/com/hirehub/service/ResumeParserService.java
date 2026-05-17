package com.hirehub.service;

import java.util.List;

public interface ResumeParserService {
    ParsedResume parse(String resumeText);

    record ParsedResume(Integer yearsExperience, List<String> skills) {
    }
}
