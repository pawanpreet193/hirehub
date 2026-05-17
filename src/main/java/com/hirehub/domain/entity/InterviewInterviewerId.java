package com.hirehub.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class InterviewInterviewerId implements Serializable {

    @Column(name = "interview_id")
    private UUID interviewId;

    @Column(name = "user_id")
    private UUID userId;
}
