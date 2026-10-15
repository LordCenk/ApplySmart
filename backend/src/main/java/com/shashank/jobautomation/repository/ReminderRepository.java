package com.shashank.jobautomation.repository;

import com.shashank.jobautomation.constant.ReminderStatus;
import com.shashank.jobautomation.entity.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    List<Reminder> findAllByUserId(Long userId);

    Optional<Reminder> findByIdAndUserId(Long id, Long userId);

    List<Reminder> findAllByUserIdAndStatus(Long userId, ReminderStatus status);

    List<Reminder> findAllByApplicationId(Long applicationId);

    List<Reminder> findAllByStatusAndReminderTimeBefore(ReminderStatus status, LocalDateTime time);

    Optional<Reminder> findByQuartzJobId(String quartzJobId);
}
