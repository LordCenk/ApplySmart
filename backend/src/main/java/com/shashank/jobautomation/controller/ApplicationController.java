package com.shashank.jobautomation.controller;

import com.shashank.jobautomation.constant.ApplicationStatus;
import com.shashank.jobautomation.dto.request.ApplicationRequest;
import com.shashank.jobautomation.dto.request.ApplicationStatusUpdateRequest;
import com.shashank.jobautomation.dto.response.ApplicationResponse;
import com.shashank.jobautomation.service.jobs.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
@Tag(name = "Application Pipeline Tracking", description = "Endpoints for tracking job applications across pipeline stages (Saved, Applied, Interviewing, Offered, etc.)")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    @Operation(summary = "Track new application", description = "Creates a new job application record linked to user, job, and resume, and automatically schedules follow-up reminders")
    public ResponseEntity<ApplicationResponse> createApplication(@Valid @RequestBody ApplicationRequest request) {
        log.info("Creating application for '{}' at '{}'", request.getJobTitle(), request.getCompanyName());
        ApplicationResponse response = applicationService.createApplication(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "List user applications", description = "Retrieves all job applications for current user, optionally filtered by status")
    public ResponseEntity<List<ApplicationResponse>> getUserApplications(
        @RequestParam(value = "status", required = false) ApplicationStatus status
    ) {
        return ResponseEntity.ok(applicationService.getUserApplications(status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get application by ID", description = "Retrieves an application details including linked resume, job description, and ATS score")
    public ResponseEntity<ApplicationResponse> getApplicationById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(applicationService.getApplicationById(id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update application pipeline status", description = "Transitions application to a new stage (e.g. APPLIED -> INTERVIEWING -> OFFERED) and schedules relevant stage alerts")
    public ResponseEntity<ApplicationResponse> updateStatus(
        @PathVariable("id") Long id,
        @Valid @RequestBody ApplicationStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(applicationService.updateStatus(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete application", description = "Removes an application from tracking")
    public ResponseEntity<Void> deleteApplication(@PathVariable("id") Long id) {
        applicationService.deleteApplication(id);
        return ResponseEntity.noContent().build();
    }
}
