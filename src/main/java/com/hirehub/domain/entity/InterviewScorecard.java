package com.hirehub.domain.entity;

import com.hirehub.domain.enums.InterviewRecommendation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "interview_scorecards")
public class InterviewScorecard extends AuditableEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "interview_id", nullable = false)
    private Interview interview;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "interviewer_id", nullable = false)
    private User interviewer;

    @Min(1) @Max(5)
    private Integer overallRating;
    @Min(1) @Max(5)
    private Integer technicalSkills;
    @Min(1) @Max(5)
    private Integer communication;
    @Min(1) @Max(5)
    private Integer problemSolving;
    @Min(1) @Max(5)
    private Integer cultureFit;

    @Column(columnDefinition = "text")
    private String strengths;
    @Column(columnDefinition = "text")
    private String weaknesses;

    @Enumerated(EnumType.STRING)
    private InterviewRecommendation recommendation;

    @Column(columnDefinition = "text")
    private String notes;

    private Instant submittedAt;
}
