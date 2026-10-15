package com.shashank.jobautomation.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shashank.jobautomation.constant.JobType;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "job_descriptions", indexes = {
    @Index(name = "idx_job_desc_user_id", columnList = "user_id"),
    @Index(name = "idx_job_desc_company", columnList = "company_name"),
    @Index(name = "idx_job_desc_title", columnList = "job_title")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobDescription extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "job_title", nullable = false, length = 150)
    private String jobTitle;

    @Column(name = "company_name", nullable = false, length = 150)
    private String companyName;

    @Column(name = "location", length = 150)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "job_type", length = 30)
    @Builder.Default
    private JobType jobType = JobType.FULL_TIME;

    @Column(name = "job_url", length = 1000)
    private String jobUrl;

    @Column(name = "raw_content", columnDefinition = "TEXT", nullable = false)
    private String rawContent;

    @Column(name = "parsed_requirements", columnDefinition = "TEXT")
    private String parsedRequirements;

    @Column(name = "min_salary")
    private Double minSalary;

    @Column(name = "max_salary")
    private Double maxSalary;

    @Column(name = "currency", length = 10)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "experience_required_years")
    private Integer experienceRequiredYears;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "job_skills",
        joinColumns = @JoinColumn(name = "job_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    @Builder.Default
    private Set<Skill> requiredSkills = new HashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "jobDescription", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MatchResult> matchResults = new ArrayList<>();
}
