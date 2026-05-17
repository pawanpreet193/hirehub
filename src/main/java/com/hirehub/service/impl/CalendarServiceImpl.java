package com.hirehub.service.impl;

import com.hirehub.domain.entity.Interview;
import com.hirehub.service.CalendarService;
import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

@Service
public class CalendarServiceImpl implements CalendarService {

    private static final DateTimeFormatter ICS_TIME = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    @Override
    public byte[] generateIcsEvent(Interview interview) {
        var application = interview.getApplication();
        String summary = "HireHub " + interview.getInterviewType() + " interview";
        String description = "Candidate: " + application.getCandidate().getFullName()
                + "\\nJob: " + application.getJobPosting().getTitle()
                + "\\nNotes: " + safe(interview.getNotes());
        String body = String.join("\r\n",
                "BEGIN:VCALENDAR",
                "VERSION:2.0",
                "PRODID:-//HireHub//Interview Scheduling//EN",
                "CALSCALE:GREGORIAN",
                "METHOD:REQUEST",
                "BEGIN:VEVENT",
                "UID:" + interview.getId() + "@hirehub",
                "DTSTAMP:" + ICS_TIME.format(java.time.Instant.now()),
                "DTSTART:" + ICS_TIME.format(interview.getScheduledAt()),
                "DTEND:" + ICS_TIME.format(interview.getScheduledAt().plusSeconds(interview.getDurationMinutes() * 60L)),
                "SUMMARY:" + escape(summary),
                "DESCRIPTION:" + escape(description),
                "LOCATION:" + escape(safe(interview.getLocationOrLink())),
                "END:VEVENT",
                "END:VCALENDAR",
                "");
        return body.getBytes(StandardCharsets.UTF_8);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String escape(String value) {
        return safe(value).replace("\\", "\\\\").replace(",", "\\,").replace(";", "\\;").replace("\n", "\\n");
    }
}
