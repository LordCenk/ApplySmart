package com.shashank.jobautomation.entity;

import com.shashank.jobautomation.constant.MatchLevel;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "match_results", indexes = {
    @Index(name = "idx_match_resume_id", columnList = "resume_id"),
    @Index(name = "idx_match_job_id", columnList = "job_description_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchResult extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_description_id", nullable = false)
    private JobDescription jobDescription;

    @Column(name = "match_score", nullable = false)
    private Double matchScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "match_level", nullable = false, length = 20)
    private MatchLevel matchLevel;

    @Column(name = "matching_skills", columnDefinition = "TEXT")
    private String matchingSkills;

    @Column(name = "missing_skills", columnDefinition = "TEXT")
    private String missingSkills;

    @Column(name = "ats_feedback", columnDefinition = "TEXT")
    private String atsFeedback;

    @Column(name = "tailored_summary", columnDefinition = "TEXT")
    private String tailoredSummary;
}
