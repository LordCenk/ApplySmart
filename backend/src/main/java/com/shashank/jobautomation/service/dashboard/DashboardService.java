package com.shashank.jobautomation.service.dashboard;

import com.shashank.jobautomation.constant.ApplicationStatus;
import com.shashank.jobautomation.constant.ReminderStatus;
import com.shashank.jobautomation.dto.response.ApplicationResponse;
import com.shashank.jobautomation.dto.response.DashboardSummaryResponse;
import com.shashank.jobautomation.entity.JobDescription;
import com.shashank.jobautomation.entity.MatchResult;
import com.shashank.jobautomation.entity.Skill;
import com.shashank.jobautomation.entity.User;
import com.shashank.jobautomation.repository.*;
import com.shashank.jobautomation.service.auth.AuthService;
import com.shashank.jobautomation.service.jobs.ApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DashboardService {

    private final ApplicationRepository applicationRepository;
    private final ResumeRepository resumeRepository;
    private final JobRepository jobRepository;
    private final MatchRepository matchRepository;
    private final ReminderRepository reminderRepository;
    private final AuthService authService;
    private final ApplicationService applicationService;

    public DashboardService(
        ApplicationRepository applicationRepository,
        ResumeRepository resumeRepository,
        JobRepository jobRepository,
        MatchRepository matchRepository,
        ReminderRepository reminderRepository,
        AuthService authService,
        ApplicationService applicationService
    ) {
        this.applicationRepository = applicationRepository;
        this.resumeRepository = resumeRepository;
        this.jobRepository = jobRepository;
        this.matchRepository = matchRepository;
        this.reminderRepository = reminderRepository;
        this.authService = authService;
        this.applicationService = applicationService;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary() {
        User user = authService.getCurrentUser();
        Long userId = user.getId();

        long totalApps = applicationRepository.countByUserId(userId);
        long savedCount = applicationRepository.countByUserIdAndStatus(userId, ApplicationStatus.SAVED);
        long appliedCount = applicationRepository.countByUserIdAndStatus(userId, ApplicationStatus.APPLIED);
        long interviewingCount = applicationRepository.countByUserIdAndStatus(userId, ApplicationStatus.INTERVIEWING);
        long offeredCount = applicationRepository.countByUserIdAndStatus(userId, ApplicationStatus.OFFERED);
        long rejectedCount = applicationRepository.countByUserIdAndStatus(userId, ApplicationStatus.REJECTED);

        long totalResumes = resumeRepository.countByUserId(userId);
        long totalJobs = jobRepository.countByUserId(userId);

        // Average ATS Match Score
        List<MatchResult> userMatches = matchRepository.findAllByResumeUserId(userId);
        double avgAts = userMatches.stream()
            .mapToDouble(MatchResult::getMatchScore)
            .average()
            .orElse(0.0);
        avgAts = Math.round(avgAts * 10.0) / 10.0;

        // Interview Conversion Rate based on all submitted applications (excluding purely SAVED draft jobs)
        long totalSubmitted = totalApps - savedCount;
        double interviewRate = (totalSubmitted > 0)
            ? (((double) (interviewingCount + offeredCount) / totalSubmitted) * 100.0)
            : 0.0;
        interviewRate = Math.round(interviewRate * 10.0) / 10.0;

        long pendingReminders = reminderRepository.findAllByUserIdAndStatus(userId, ReminderStatus.PENDING).size();

        // Recent 5 applications
        List<ApplicationResponse> recentApps = applicationService.getUserApplications(null).stream()
            .limit(5)
            .collect(Collectors.toList());

        // Top skills requested across user's saved job descriptions
        List<JobDescription> userJobs = jobRepository.findAllByUserId(userId);
        Map<String, Integer> skillCounts = new HashMap<>();
        for (JobDescription jd : userJobs) {
            for (Skill s : jd.getRequiredSkills()) {
                skillCounts.merge(s.getName(), 1, Integer::sum);
            }
        }

        List<String> topSkills = skillCounts.entrySet().stream()
            .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
            .limit(8)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());

        return DashboardSummaryResponse.builder()
            .totalApplications(totalApps)
            .savedCount(savedCount)
            .appliedCount(appliedCount)
            .interviewingCount(interviewingCount)
            .offeredCount(offeredCount)
            .rejectedCount(rejectedCount)
            .totalResumes(totalResumes)
            .totalJobsTracked(totalJobs)
            .averageAtsScore(avgAts)
            .interviewRate(interviewRate)
            .pendingRemindersCount(pendingReminders)
            .recentApplications(recentApps)
            .topSkillsInDemand(topSkills)
            .build();
    }
}
