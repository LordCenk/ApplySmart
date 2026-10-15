package com.shashank.jobautomation.controller;

import com.shashank.jobautomation.dto.request.JobRequest;
import com.shashank.jobautomation.dto.response.JobResponse;
import com.shashank.jobautomation.service.jobs.JobService;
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
@RequestMapping("/jobs")
@Tag(name = "Job Description Management", description = "Endpoints for creating, managing, and parsing target job postings")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping
    @Operation(summary = "Create & parse job description", description = "Saves a target job description, extracts required technical skills, and stores it for the current user")
    public ResponseEntity<JobResponse> createJob(@Valid @RequestBody JobRequest request) {
        log.info("Creating new job description for '{}' at '{}'", request.getJobTitle(), request.getCompanyName());
        JobResponse response = jobService.createJobDescription(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "List user jobs", description = "Retrieves all target job postings saved by the current user")
    public ResponseEntity<List<JobResponse>> getUserJobs() {
        return ResponseEntity.ok(jobService.getCurrentUserJobs());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job by ID", description = "Retrieves a specific job posting record")
    public ResponseEntity<JobResponse> getJobById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update job description", description = "Updates details of an existing job posting")
    public ResponseEntity<JobResponse> updateJob(
        @PathVariable("id") Long id,
        @Valid @RequestBody JobRequest request
    ) {
        return ResponseEntity.ok(jobService.updateJob(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete job description", description = "Deletes a job posting record")
    public ResponseEntity<Void> deleteJob(@PathVariable("id") Long id) {
        jobService.deleteJob(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/parse")
    @Operation(summary = "Parse job description text", description = "Extracts salary ranges, required vs preferred skills, experience years, and responsibilities on-the-fly")
    public ResponseEntity<com.shashank.jobautomation.dto.response.ParsedJobResponse> parseJobText(
        @Valid @RequestBody com.shashank.jobautomation.dto.request.ParseTextRequest request
    ) {
        log.info("Received request to parse job description text");
        return ResponseEntity.ok(jobService.parseJobText(request.getText()));
    }
}
