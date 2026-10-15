package com.shashank.jobautomation;

import com.shashank.jobautomation.constant.ApplicationStatus;
import com.shashank.jobautomation.constant.JobType;
import com.shashank.jobautomation.constant.ReminderStatus;
import com.shashank.jobautomation.dto.request.ApplicationRequest;
import com.shashank.jobautomation.dto.request.ApplicationStatusUpdateRequest;
import com.shashank.jobautomation.dto.request.JobRequest;
import com.shashank.jobautomation.dto.request.RegisterRequest;
import com.shashank.jobautomation.dto.response.*;
import com.shashank.jobautomation.entity.Reminder;
import com.shashank.jobautomation.repository.ReminderRepository;
import com.shashank.jobautomation.service.auth.AuthService;
import com.shashank.jobautomation.service.dashboard.DashboardService;
import com.shashank.jobautomation.service.jobs.ApplicationService;
import com.shashank.jobautomation.service.jobs.JobService;
import com.shashank.jobautomation.service.matching.MatchService;
import com.shashank.jobautomation.service.resume.ResumeService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class ApplySmartPipelineIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private JobService jobService;

    @Autowired
    private MatchService matchService;

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private ReminderRepository reminderRepository;

    @Test
    @DisplayName("Full End-to-End Pipeline: User Registration -> Resume Ingestion -> JD Creation -> ATS Match -> Application Tracking -> Auto Reminders -> Dashboard Summary")
    void testEndToEndApplicationPipeline() throws Exception {
        // Step 1: Register User
        RegisterRequest registerReq = RegisterRequest.builder()
            .fullName("Jane Doe")
            .email("jane.doe@example.com")
            .password("SecurePass123!")
            .phoneNumber("+1 (555) 987-6543")
            .build();
        AuthResponse auth = authService.register(registerReq);
        assertNotNull(auth.getToken());
        assertEquals("jane.doe@example.com", auth.getEmail());

        // Set security context for subsequent operations
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(auth.getEmail(), null, List.of())
        );

        // Step 2: Upload and process Resume file
        String resumeContent = """
            Jane Doe
            jane.doe@example.com | +1 (555) 987-6543 | https://www.linkedin.com/in/janedoe
            San Francisco, CA
            
            SUMMARY
            Senior Backend Engineer with 6 years building distributed microservices using Java and Spring Boot on AWS.
            
            TECHNICAL SKILLS
            Languages: Java, Python, SQL
            Frameworks: Spring Boot, Spring Security, Hibernate
            Cloud & DevOps: Docker, Kubernetes, AWS, CI/CD, Git
            Databases: PostgreSQL, Redis
            
            EXPERIENCE
            Senior Software Engineer | Tech Corp | 2020 - Present
            • Built distributed payment microservices in Java and Spring Boot with Docker and Kubernetes.
            • Optimized PostgreSQL queries and AWS infrastructure.
            
            Software Engineer | Cloud Co | 2018 - 2020
            • Developed REST APIs with Java and PostgreSQL.
            
            EDUCATION
            B.S. in Computer Science | Stanford University | 2014 - 2018
            """;

        MockMultipartFile resumeFile = new MockMultipartFile(
            "file",
            "jane_doe_resume.txt",
            "text/plain",
            resumeContent.getBytes(StandardCharsets.UTF_8)
        );

        ResumeResponse resume = resumeService.uploadAndProcessResume(resumeFile, "Senior Java Resume 2026", true);
        assertNotNull(resume.getId());
        assertTrue(resume.isPrimary());
        assertTrue(resume.getSkills().contains("Java"), "Extracted skills should contain Java");
        assertTrue(resume.getSkills().contains("Spring Boot"), "Extracted skills should contain Spring Boot");
        assertTrue(resume.getSkills().contains("Kubernetes"), "Extracted skills should contain Kubernetes");

        // Step 3: Create target Job Description
        String jdContent = """
            We are looking for a Senior Backend Engineer to join our Payments Infrastructure team.
            Requirements:
            • Strong experience with Java and Spring Boot
            • Hands-on expertise with Docker and Kubernetes
            • Experience deploying on AWS and managing PostgreSQL databases
            • At least 5 years of software engineering experience
            """;

        JobRequest jobReq = JobRequest.builder()
            .jobTitle("Senior Backend Engineer")
            .companyName("Stripe")
            .location("San Francisco, CA (Hybrid)")
            .jobType(JobType.FULL_TIME)
            .rawContent(jdContent)
            .minSalary(160000.0)
            .maxSalary(210000.0)
            .experienceRequiredYears(5)
            .build();

        JobResponse job = jobService.createJobDescription(jobReq);
        assertNotNull(job.getId());
        assertEquals("Stripe", job.getCompanyName());
        assertTrue(job.getRequiredSkills().contains("Java"));
        assertTrue(job.getRequiredSkills().contains("Spring Boot"));

        // Step 4: Evaluate ATS Match between Resume and Job Description
        AtsMatchResponse match = matchService.evaluateAndSaveMatch(resume.getId(), job.getId());
        assertNotNull(match);
        assertNotNull(match.getMatchResultId());
        assertTrue(match.getOverallScore() >= 80.0, "Overall ATS compatibility score should be >= 80%");
        assertTrue(match.getMatchedSkills().contains("Java"));
        assertTrue(match.getMatchedSkills().contains("Spring Boot"));
        assertTrue(match.getMatchedSkills().contains("Docker"));
        assertTrue(match.getMatchedSkills().contains("Kubernetes"));

        // Step 5: Create Job Application (moves to APPLIED)
        ApplicationRequest appReq = ApplicationRequest.builder()
            .companyName(job.getCompanyName())
            .jobTitle(job.getJobTitle())
            .jobDescriptionId(job.getId())
            .resumeId(resume.getId())
            .location(job.getLocation())
            .status(ApplicationStatus.APPLIED)
            .notes("Applied through Stripe careers page with tailored resume.")
            .build();

        ApplicationResponse app = applicationService.createApplication(appReq);
        assertNotNull(app.getId());
        assertEquals(ApplicationStatus.APPLIED, app.getStatus());
        assertNotNull(app.getAtsScore(), "Application should link to computed ATS match score");

        // Step 6: Verify automated follow-up reminder was triggered by the APPLIED status
        List<Reminder> reminders = reminderRepository.findAllByApplicationId(app.getId());
        assertFalse(reminders.isEmpty(), "An automatic follow-up reminder should be scheduled");
        assertEquals(ReminderStatus.PENDING, reminders.get(0).getStatus());
        assertTrue(reminders.get(0).getTitle().contains("Follow up with Stripe"));

        // Step 7: Transition Application status: APPLIED -> INTERVIEWING
        ApplicationStatusUpdateRequest statusUpdate = ApplicationStatusUpdateRequest.builder()
            .status(ApplicationStatus.INTERVIEWING)
            .notes("Recruiter reached out! Round 1 scheduled for next week.")
            .build();

        ApplicationResponse updatedApp = applicationService.updateStatus(app.getId(), statusUpdate);
        assertEquals(ApplicationStatus.INTERVIEWING, updatedApp.getStatus());

        // Step 8: Verify Dashboard Summary reflects live metrics
        DashboardSummaryResponse dashboard = dashboardService.getDashboardSummary();
        assertNotNull(dashboard);
        assertEquals(1, dashboard.getTotalApplications());
        assertEquals(1, dashboard.getInterviewingCount());
        assertEquals(1, dashboard.getTotalResumes());
        assertEquals(1, dashboard.getTotalJobsTracked());
        assertTrue(dashboard.getInterviewRate() >= 100.0, "Interview conversion rate should be 100%");
        assertTrue(dashboard.getAverageAtsScore() >= 80.0, "Average ATS score should reflect the Stripe evaluation");
        assertTrue(dashboard.getPendingRemindersCount() >= 1, "Should have pending reminders");
        assertFalse(dashboard.getRecentApplications().isEmpty());
    }
}
