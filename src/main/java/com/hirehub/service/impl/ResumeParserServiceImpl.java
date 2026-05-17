package com.hirehub.service.impl;

import com.hirehub.service.ResumeParserService;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class ResumeParserServiceImpl implements ResumeParserService {

    private static final List<String> KNOWN_SKILLS = List.of("Java", "Spring Boot", "PostgreSQL", "Redis", "AWS", "React", "Figma", "SQL", "Docker");
    private static final Pattern YEARS = Pattern.compile("(\\d+)\\+?\\s+years?", Pattern.CASE_INSENSITIVE);

    @Override
    public ParsedResume parse(String resumeText) {
        String text = resumeText == null ? "" : resumeText;
        Integer years = YEARS.matcher(text).results()
                .map(match -> Integer.parseInt(match.group(1)))
                .max(Integer::compareTo)
                .orElse(null);
        String lower = text.toLowerCase(Locale.ROOT);
        List<String> skills = KNOWN_SKILLS.stream()
                .filter(skill -> lower.contains(skill.toLowerCase(Locale.ROOT)))
                .toList();
        return new ParsedResume(years, skills);
    }
}
