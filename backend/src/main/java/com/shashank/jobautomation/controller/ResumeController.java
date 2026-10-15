package com.shashank.jobautomation.controller;

import com.shashank.jobautomation.dto.request.ParseTextRequest;
import com.shashank.jobautomation.dto.response.ParsedResumeResponse;
import com.shashank.jobautomation.dto.response.ResumeResponse;
import com.shashank.jobautomation.service.parser.ResumeParserService;
import com.shashank.jobautomation.service.resume.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/resumes")
@RequiredArgsConstructor
@Tag(name = "Resume Parser & Management", description = "APIs for uploading, persisting, parsing, and managing resumes")
public class ResumeController {

    private final ResumeService resumeService;
    private final ResumeParserService resumeParserService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload and persist resume", description = "Uploads resume file (PDF/Word), stores physically in uploads/resumes, parses content & skills, and creates a database record for current user")
    public ResponseEntity<ResumeResponse> uploadResume(
        @RequestParam("file") MultipartFile file,
        @RequestParam(value = "title", required = false) String title,
        @RequestParam(value = "isPrimary", defaultValue = "false") boolean isPrimary
    ) throws IOException {
        log.info("Received request to upload resume: filename='{}', title='{}', isPrimary={}",
            file.getOriginalFilename(), title, isPrimary);
        ResumeResponse response = resumeService.uploadAndProcessResume(file, title, isPrimary);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get user resumes", description = "Retrieves all saved resumes belonging to the currently authenticated user")
    public ResponseEntity<List<ResumeResponse>> getUserResumes() {
        return ResponseEntity.ok(resumeService.getCurrentUserResumes());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get resume by ID", description = "Fetches a specific resume by ID")
    public ResponseEntity<ResumeResponse> getResumeById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(resumeService.getResumeById(id));
    }

    @PutMapping("/{id}/primary")
    @Operation(summary = "Set primary resume", description = "Designates this resume as the user's primary/default resume for matches and applications")
    public ResponseEntity<ResumeResponse> setPrimaryResume(@PathVariable("id") Long id) {
        return ResponseEntity.ok(resumeService.setPrimaryResume(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete resume", description = "Deletes a resume record and removes its physical file from storage")
    public ResponseEntity<Void> deleteResume(@PathVariable("id") Long id) {
        resumeService.deleteResume(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/parse", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Quick parse file (no DB persist)", description = "Fast in-memory preview of structured text, contact info, and skills without saving to database")
    public ResponseEntity<ParsedResumeResponse> parseResumeFile(@RequestParam("file") MultipartFile file) throws IOException {
        ParsedResumeResponse response = resumeParserService.parseResume(file);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/parse-text", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Quick parse text (no DB persist)", description = "Extracts structured sections and skills from raw pasted text without saving to database")
    public ResponseEntity<ParsedResumeResponse> parseResumeText(@Valid @RequestBody ParseTextRequest request) {
        ParsedResumeResponse response = resumeParserService.parseResumeText(request.getText());
        return ResponseEntity.ok(response);
    }
}
