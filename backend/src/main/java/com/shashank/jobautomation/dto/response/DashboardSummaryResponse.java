package com.shashank.jobautomation.dto.response;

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
public class DashboardSummaryResponse {

    private long totalApplications;
    private long savedCount;
    private long appliedCount;
    private long interviewingCount;
    private long offeredCount;
    private long rejectedCount;

    private long totalResumes;
    private long totalJobsTracked;
    private double averageAtsScore;
    private double interviewRate;
    private long pendingRemindersCount;

    @Builder.Default
    private List<ApplicationResponse> recentApplications = new ArrayList<>();

    @Builder.Default
    private List<String> topSkillsInDemand = new ArrayList<>();
}
