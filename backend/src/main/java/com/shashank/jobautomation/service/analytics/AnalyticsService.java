package com.shashank.jobautomation.service.analytics;

import com.shashank.jobautomation.constant.ApplicationStatus;
import com.shashank.jobautomation.dto.response.AnalyticsResponse;
import com.shashank.jobautomation.entity.MatchResult;
import com.shashank.jobautomation.entity.User;
import com.shashank.jobautomation.repository.ApplicationRepository;
import com.shashank.jobautomation.repository.MatchRepository;
import com.shashank.jobautomation.service.auth.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ApplicationRepository applicationRepository;
    private final MatchRepository matchRepository;
    private final AuthService authService;

    @Transactional(readOnly = true)
    public AnalyticsResponse getAnalytics() {
        User user = authService.getCurrentUser();
        Long userId = user.getId();

        // 1. Stage Distribution
        Map<String, Long> stageDist = new LinkedHashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            long count = applicationRepository.countByUserIdAndStatus(userId, status);
            stageDist.put(status.name(), count);
        }

        // 2. Aggregate Missing Skills Frequency
        List<MatchResult> userMatches = matchRepository.findAllByResumeUserId(userId);
        Map<String, Integer> missingSkillFreq = new HashMap<>();

        for (MatchResult mr : userMatches) {
            if (mr.getMissingSkills() != null && !mr.getMissingSkills().isBlank()) {
                String[] skills = mr.getMissingSkills().split(",");
                for (String s : skills) {
                    String trimmed = s.trim();
                    if (!trimmed.isBlank()) {
                        missingSkillFreq.merge(trimmed, 1, Integer::sum);
                    }
                }
            }
        }

        // Sort top missing skills by frequency descending
        Map<String, Integer> sortedMissing = new LinkedHashMap<>();
        missingSkillFreq.entrySet().stream()
            .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
            .limit(10)
            .forEach(e -> sortedMissing.put(e.getKey(), e.getValue()));

        // 3. Average Match Score
        double avgScore = userMatches.stream()
            .mapToDouble(MatchResult::getMatchScore)
            .average()
            .orElse(0.0);
        avgScore = Math.round(avgScore * 10.0) / 10.0;

        // 4. Response Rate Percentage
        long appliedCount = stageDist.getOrDefault(ApplicationStatus.APPLIED.name(), 0L);
        long progressedCount = stageDist.getOrDefault(ApplicationStatus.SCREENING.name(), 0L)
            + stageDist.getOrDefault(ApplicationStatus.INTERVIEWING.name(), 0L)
            + stageDist.getOrDefault(ApplicationStatus.OFFERED.name(), 0L)
            + stageDist.getOrDefault(ApplicationStatus.REJECTED.name(), 0L);

        double responseRate = (appliedCount + progressedCount > 0)
            ? (((double) progressedCount / (appliedCount + progressedCount)) * 100.0)
            : 0.0;
        responseRate = Math.round(responseRate * 10.0) / 10.0;

        long totalApps = applicationRepository.countByUserId(userId);

        return AnalyticsResponse.builder()
            .stageDistribution(stageDist)
            .topMissingSkills(sortedMissing)
            .averageMatchScore(avgScore)
            .totalApplications(totalApps)
            .responseRatePercentage(responseRate)
            .build();
    }
}
