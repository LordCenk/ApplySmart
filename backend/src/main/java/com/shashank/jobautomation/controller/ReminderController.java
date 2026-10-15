package com.shashank.jobautomation.controller;

import com.shashank.jobautomation.constant.ReminderStatus;
import com.shashank.jobautomation.entity.Reminder;
import com.shashank.jobautomation.service.scheduler.ReminderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/reminders")
@RequiredArgsConstructor
@Tag(name = "Reminders & Scheduled Follow-ups", description = "Endpoints for managing interview reminders and application follow-up notifications")
public class ReminderController {

    private final ReminderService reminderService;

    @GetMapping
    @Operation(summary = "List reminders", description = "Retrieves all reminders for the current user, optionally filtered by status (PENDING, SENT, CANCELLED)")
    public ResponseEntity<List<Reminder>> getReminders(
        @RequestParam(value = "status", required = false) ReminderStatus status
    ) {
        return ResponseEntity.ok(reminderService.getCurrentUserReminders(status));
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Mark reminder as completed", description = "Updates reminder status to SENT")
    public ResponseEntity<Reminder> completeReminder(@PathVariable("id") Long id) {
        return ResponseEntity.ok(reminderService.markReminderCompleted(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete reminder", description = "Deletes a reminder alert")
    public ResponseEntity<Void> deleteReminder(@PathVariable("id") Long id) {
        reminderService.deleteReminder(id);
        return ResponseEntity.noContent().build();
    }
}
