package com.shashank.jobautomation.service.scheduler;

import com.shashank.jobautomation.constant.ReminderStatus;
import com.shashank.jobautomation.constant.ReminderType;
import com.shashank.jobautomation.entity.Application;
import com.shashank.jobautomation.entity.Reminder;
import com.shashank.jobautomation.entity.User;
import com.shashank.jobautomation.exception.ResourceNotFoundException;
import com.shashank.jobautomation.repository.ReminderRepository;
import com.shashank.jobautomation.service.auth.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final AuthService authService;

    @Transactional
    public Reminder createFollowUpReminder(Application application, int daysFromNow) {
        LocalDateTime scheduledTime = LocalDateTime.now().plusDays(daysFromNow);
        Reminder reminder = Reminder.builder()
            .user(application.getUser())
            .application(application)
            .title(String.format("Follow up with %s for %s role", application.getCompanyName(), application.getJobTitle()))
            .description(String.format("It has been %d days since you applied. Check application status or send a polite check-in email.", daysFromNow))
            .reminderType(ReminderType.FOLLOW_UP)
            .reminderTime(scheduledTime)
            .status(ReminderStatus.PENDING)
            .isEmailSent(false)
            .build();

        Reminder saved = reminderRepository.save(reminder);
        log.info("Scheduled automatic follow-up reminder id={} for application id={} at {}",
            saved.getId(), application.getId(), scheduledTime);
        return saved;
    }

    @Transactional
    public Reminder createInterviewReminder(Application application, LocalDateTime interviewTime) {
        Reminder reminder = Reminder.builder()
            .user(application.getUser())
            .application(application)
            .title(String.format("Interview with %s (%s)", application.getCompanyName(), application.getJobTitle()))
            .description("Prepare technical portfolio, STAR stories, and questions for the interviewer.")
            .reminderType(ReminderType.INTERVIEW_PREP)
            .reminderTime(interviewTime != null ? interviewTime : LocalDateTime.now().plusDays(2))
            .status(ReminderStatus.PENDING)
            .isEmailSent(false)
            .build();

        return reminderRepository.save(reminder);
    }

    @Transactional(readOnly = true)
    public List<Reminder> getCurrentUserReminders(ReminderStatus status) {
        User user = authService.getCurrentUser();
        if (status != null) {
            return reminderRepository.findAllByUserIdAndStatus(user.getId(), status);
        }
        return reminderRepository.findAllByUserId(user.getId());
    }

    @Transactional
    public Reminder markReminderCompleted(Long reminderId) {
        User user = authService.getCurrentUser();
        Reminder reminder = reminderRepository.findByIdAndUserId(reminderId, user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Reminder not found with id: " + reminderId));

        reminder.setStatus(ReminderStatus.SENT);
        return reminderRepository.save(reminder);
    }

    @Transactional
    public void deleteReminder(Long reminderId) {
        User user = authService.getCurrentUser();
        Reminder reminder = reminderRepository.findByIdAndUserId(reminderId, user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Reminder not found with id: " + reminderId));

        reminderRepository.delete(reminder);
    }
}
