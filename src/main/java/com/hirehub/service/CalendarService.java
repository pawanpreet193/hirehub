package com.hirehub.service;

import com.hirehub.domain.entity.Interview;

public interface CalendarService {
    byte[] generateIcsEvent(Interview interview);
}
