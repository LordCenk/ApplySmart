package com.shashank.jobautomation.controller;

import com.shashank.jobautomation.dto.request.MatchRequest;
import com.shashank.jobautomation.dto.response.AtsMatchResponse;
import com.shashank.jobautomation.service.matching.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/matches")
@RequiredArgsConstructor
@Tag(name = "ATS Matching & Scoring", description = "Endpoints for computing ATS compatibility, skill gaps, and resume recommendations")
public class MatchController {

    private final MatchService matchService;

    @PostMapping("/calculate")
    @Operation(summary = "Calculate instant match", description = "Computes ATS score, keyword similarity, and skill gaps between raw resume text and job description text on-the-fly")
    public ResponseEntity<AtsMatchResponse> calculateInstantMatch(@RequestBody MatchRequest request) {
        log.info("Received request for instant ATS match calculation");
        AtsMatchResponse response = matchService.calculateInstantMatch(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/evaluate")
    @Operation(summary = "Evaluate and persist match", description = "Evaluates compatibility between a saved Resume and JobDescription in the database, and stores the MatchResult")
    public ResponseEntity<AtsMatchResponse> evaluateMatch(
        @RequestParam("resumeId") Long resumeId,
        @RequestParam("jobDescriptionId") Long jobDescriptionId
    ) {
        log.info("Received request to evaluate match between resumeId={} and jobDescriptionId={}", resumeId, jobDescriptionId);
        AtsMatchResponse response = matchService.evaluateAndSaveMatch(resumeId, jobDescriptionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get match result by ID", description = "Fetches a previously stored MatchResult and its ATS score breakdown")
    public ResponseEntity<AtsMatchResponse> getMatchById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(matchService.getMatchById(id));
    }

    @GetMapping("/resume/{resumeId}")
    @Operation(summary = "Get matches for resume", description = "Fetches all stored match evaluations associated with a given resume")
    public ResponseEntity<List<AtsMatchResponse>> getMatchesForResume(@PathVariable("resumeId") Long resumeId) {
        return ResponseEntity.ok(matchService.getMatchesForResume(resumeId));
    }
}
