package com.shashank.jobautomation.dto.response;

import com.shashank.jobautomation.constant.MatchLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AtsMatchResponse {

    private Long matchResultId;
    private Double overallScore;
    private MatchLevel matchLevel;

    // Granular Score Breakdown
    private Double skillScore;
    private Double keywordScore;
    private Double experienceScore;

    // Detailed Skill Gap Mapping
    @Builder.Default
    private List<String> matchedSkills = new ArrayList<>();

    @Builder.Default
    private List<String> missingSkills = new ArrayList<>();

    @Builder.Default
    private List<String> additionalSkills = new ArrayList<>();

    // Experience Alignment
    private Double candidateYearsOfExperience;
    private Integer requiredYearsOfExperience;

    // Actionable ATS Advice & Feedback
    @Builder.Default
    private List<String> recommendations = new ArrayList<>();

    private String atsSummary;
}
