package com.shashank.jobautomation.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsResponse {

    @Builder.Default
    private Map<String, Long> stageDistribution = new HashMap<>();

    @Builder.Default
    private Map<String, Integer> topMissingSkills = new HashMap<>();

    private double averageMatchScore;
    private long totalApplications;
    private double responseRatePercentage;
}
