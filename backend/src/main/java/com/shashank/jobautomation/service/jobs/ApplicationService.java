package com.shashank.jobautomation.service.jobs;

import com.shashank.jobautomation.constant.ApplicationStatus;
import com.shashank.jobautomation.dto.request.ApplicationRequest;
import com.shashank.jobautomation.dto.request.ApplicationStatusUpdateRequest;
import com.shashank.jobautomation.dto.response.ApplicationResponse;
import com.shashank.jobautomation.entity.*;
import com.shashank.jobautomation.exception.ResourceNotFoundException;
import com.shashank.jobautomation.repository.*;
import com.shashank.jobautomation.service.auth.AuthService;
import com.shashank.jobautomation.service.scheduler.ReminderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final MatchRepository matchRepository;
    private final AuthService authService;
    private final ReminderService reminderService;

    @Transactional
    public ApplicationResponse createApplication(ApplicationRequest request) {
        User user = authService.getCurrentUser();

        JobDescription jd = null;
        if (request.getJobDescriptionId() != null) {
            jd = jobRepository.findByIdAndUserId(request.getJobDescriptionId(), user.getId()).orElse(null);
        }

        Resume resume = null;
        if (request.getResumeId() != null) {
            resume = resumeRepository.findByIdAndUserId(request.getResumeId(), user.getId()).orElse(null);
        } else {
            // Default to primary resume if none explicitly specified
            resume = resumeRepository.findByUserIdAndIsPrimaryTrue(user.getId()).orElse(null);
        }

        LocalDate appliedDate = request.getAppliedDate();
        if (request.getStatus() == ApplicationStatus.APPLIED && appliedDate == null) {
            appliedDate = LocalDate.now();
        }

        Application application = Application.builder()
            .user(user)
            .jobDescription(jd)
            .resume(resume)
            .companyName(request.getCompanyName())
            .jobTitle(request.getJobTitle())
            .jobUrl(request.getJobUrl())
            .location(request.getLocation())
            .salary(request.getSalary())
            .status(request.getStatus() != null ? request.getStatus() : ApplicationStatus.SAVED)
            .appliedDate(appliedDate)
            .lastContactDate(LocalDate.now())
            .contactPersonName(request.getContactPersonName())
            .contactEmail(request.getContactEmail())
            .notes(request.getNotes())
            .build();

        Application saved = applicationRepository.save(application);
        log.info("Created Application id={} for company='{}', title='{}', status={}",
            saved.getId(), saved.getCompanyName(), saved.getJobTitle(), saved.getStatus());

        // Cross-functional automation: Auto-schedule a 7-day follow-up reminder if status is APPLIED
        if (saved.getStatus() == ApplicationStatus.APPLIED) {
            reminderService.createFollowUpReminder(saved, 7);
        }

        return mapToResponse(saved);
    }

    @Transactional
    public ApplicationResponse updateStatus(Long id, ApplicationStatusUpdateRequest request) {
        User user = authService.getCurrentUser();
        Application app = applicationRepository.findByIdAndUserId(id, user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));

        ApplicationStatus previousStatus = app.getStatus();
        app.setStatus(request.getStatus());
        app.setLastContactDate(LocalDate.now());

        if (request.getNotes() != null && !request.getNotes().isBlank()) {
            String updatedNotes = (app.getNotes() != null ? app.getNotes() + "\n" : "") +
                "[" + LocalDate.now() + " - " + request.getStatus() + "]: " + request.getNotes();
            app.setNotes(updatedNotes);
        }

        Application updated = applicationRepository.save(app);
        log.info("Transitioned Application id={} status from {} -> {}", id, previousStatus, updated.getStatus());

        // Automated Trigger: If status moves to INTERVIEWING, schedule an interview preparation reminder
        if (updated.getStatus() == ApplicationStatus.INTERVIEWING && previousStatus != ApplicationStatus.INTERVIEWING) {
            reminderService.createInterviewReminder(updated, LocalDateTime.now().plusDays(2));
        }

        return mapToResponse(updated);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getUserApplications(ApplicationStatus status) {
        User user = authService.getCurrentUser();
        List<Application> apps = (status != null)
            ? applicationRepository.findAllByUserIdAndStatus(user.getId(), status)
            : applicationRepository.findAllByUserIdOrderByCreatedAtDesc(user.getId());

        return apps.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getApplicationById(Long id) {
        User user = authService.getCurrentUser();
        Application app = applicationRepository.findByIdAndUserId(id, user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
        return mapToResponse(app);
    }

    @Transactional
    public void deleteApplication(Long id) {
        User user = authService.getCurrentUser();
        Application app = applicationRepository.findByIdAndUserId(id, user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));

        applicationRepository.delete(app);
        log.info("Deleted Application id={}", id);
    }

    private ApplicationResponse mapToResponse(Application app) {
        Double atsScore = null;
        if (app.getResume() != null && app.getJobDescription() != null) {
            Optional<MatchResult> match = matchRepository.findByResumeIdAndJobDescriptionId(
                app.getResume().getId(), app.getJobDescription().getId()
            );
            if (match.isPresent()) {
                atsScore = match.get().getMatchScore();
            }
        }

        return ApplicationResponse.builder()
            .id(app.getId())
            .companyName(app.getCompanyName())
            .jobTitle(app.getJobTitle())
            .jobUrl(app.getJobUrl())
            .location(app.getLocation())
            .salary(app.getSalary())
            .status(app.getStatus())
            .appliedDate(app.getAppliedDate())
            .lastContactDate(app.getLastContactDate())
            .contactPersonName(app.getContactPersonName())
            .contactEmail(app.getContactEmail())
            .notes(app.getNotes())
            .jobDescriptionId(app.getJobDescription() != null ? app.getJobDescription().getId() : null)
            .resumeId(app.getResume() != null ? app.getResume().getId() : null)
            .resumeTitle(app.getResume() != null ? app.getResume().getTitle() : null)
            .atsScore(atsScore)
            .createdAt(app.getCreatedAt())
            .updatedAt(app.getUpdatedAt())
            .build();
    }
}
