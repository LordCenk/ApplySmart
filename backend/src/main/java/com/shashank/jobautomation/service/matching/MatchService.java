package com.shashank.jobautomation.service.matching;

import com.shashank.jobautomation.dto.request.MatchRequest;
import com.shashank.jobautomation.dto.response.AtsMatchResponse;
import com.shashank.jobautomation.entity.JobDescription;
import com.shashank.jobautomation.entity.MatchResult;
import com.shashank.jobautomation.entity.Resume;
import com.shashank.jobautomation.entity.Skill;
import com.shashank.jobautomation.exception.ResourceNotFoundException;
import com.shashank.jobautomation.repository.JobRepository;
import com.shashank.jobautomation.repository.MatchRepository;
import com.shashank.jobautomation.repository.ResumeRepository;
import com.shashank.jobautomation.service.parser.ResumeStructureParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MatchService {

    private final AtsScoringService atsScoringService;
    private final ResumeStructureParser structureParser;
    private final ResumeRepository resumeRepository;
    private final JobRepository jobRepository;
    private final MatchRepository matchRepository;

    /**
     * Calculates match on-the-fly from raw text without requiring pre-saved entities.
     */
    public AtsMatchResponse calculateInstantMatch(MatchRequest request) {
        String resumeText = request.getResumeText() != null ? request.getResumeText() : "";
        String jdText = request.getJobDescriptionText() != null ? request.getJobDescriptionText() : "";

        // Extract skills from resume and JD
        Set<String> resumeSkills = structureParser.extractSkills(resumeText, Collections.emptyMap());
        Set<String> jdSkills = structureParser.extractSkills(jdText, Collections.emptyMap());
        Double yearsOfExp = structureParser.estimateYearsOfExperience(resumeText);

        log.info("Calculating instant ATS match: resumeSkills={}, jdSkills={}", resumeSkills.size(), jdSkills.size());
        return atsScoringService.evaluateMatch(
            resumeSkills, resumeText, yearsOfExp,
            jdSkills, jdText, 3 // Default 3 years baseline if not specified
        );
    }

    /**
     * Evaluates compatibility between saved Resume and JobDescription, and persists the MatchResult.
     */
    @Transactional
    public AtsMatchResponse evaluateAndSaveMatch(Long resumeId, Long jobDescriptionId) {
        Resume resume = resumeRepository.findById(resumeId)
            .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + resumeId));

        JobDescription jd = jobRepository.findById(jobDescriptionId)
            .orElseThrow(() -> new ResourceNotFoundException("JobDescription not found with id: " + jobDescriptionId));

        Set<String> resumeSkills = resume.getSkills().stream()
            .map(Skill::getName)
            .collect(Collectors.toSet());

        // If resume has no skills mapped yet, extract them on the fly from parsed content
        if (resumeSkills.isEmpty() && resume.getParsedContent() != null) {
            resumeSkills = structureParser.extractSkills(resume.getParsedContent(), Collections.emptyMap());
        }

        Set<String> jdSkills = jd.getRequiredSkills().stream()
            .map(Skill::getName)
            .collect(Collectors.toSet());

        if (jdSkills.isEmpty() && jd.getRawContent() != null) {
            jdSkills = structureParser.extractSkills(jd.getRawContent(), Collections.emptyMap());
        }

        AtsMatchResponse response = atsScoringService.evaluateMatch(
            resumeSkills,
            resume.getParsedContent() != null ? resume.getParsedContent() : "",
            resume.getYearsOfExperience(),
            jdSkills,
            jd.getRawContent() != null ? jd.getRawContent() : "",
            jd.getExperienceRequiredYears()
        );

        // Find existing match or create a new one
        MatchResult matchResult = matchRepository.findByResumeIdAndJobDescriptionId(resumeId, jobDescriptionId)
            .orElse(MatchResult.builder()
                .resume(resume)
                .jobDescription(jd)
                .build());

        matchResult.setMatchScore(response.getOverallScore());
        matchResult.setMatchLevel(response.getMatchLevel());
        matchResult.setMatchingSkills(String.join(", ", response.getMatchedSkills()));
        matchResult.setMissingSkills(String.join(", ", response.getMissingSkills()));
        matchResult.setAtsFeedback(String.join("\n• ", response.getRecommendations()));
        matchResult.setTailoredSummary(response.getAtsSummary());

        MatchResult saved = matchRepository.save(matchResult);
        response.setMatchResultId(saved.getId());

        log.info("Saved MatchResult id={} for resumeId={} and jobDescriptionId={}, score={}",
            saved.getId(), resumeId, jobDescriptionId, saved.getMatchScore());

        return response;
    }

    /**
     * Retrieves an existing match result by ID.
     */
    @Transactional(readOnly = true)
    public AtsMatchResponse getMatchById(Long id) {
        MatchResult mr = matchRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("MatchResult not found with id: " + id));

        return mapToResponse(mr);
    }

    /**
     * Retrieves all saved matches for a specific resume.
     */
    @Transactional(readOnly = true)
    public List<AtsMatchResponse> getMatchesForResume(Long resumeId) {
        return matchRepository.findAllByResumeId(resumeId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    private AtsMatchResponse mapToResponse(MatchResult mr) {
        List<String> matched = parseCommaSeparated(mr.getMatchingSkills());
        List<String> missing = parseCommaSeparated(mr.getMissingSkills());
        List<String> recommendations = mr.getAtsFeedback() != null
            ? Arrays.stream(mr.getAtsFeedback().split("\n• |• "))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toList())
            : Collections.emptyList();

        return AtsMatchResponse.builder()
            .matchResultId(mr.getId())
            .overallScore(mr.getMatchScore())
            .matchLevel(mr.getMatchLevel())
            .matchedSkills(matched)
            .missingSkills(missing)
            .recommendations(recommendations)
            .atsSummary(mr.getTailoredSummary())
            .build();
    }

    private List<String> parseCommaSeparated(String text) {
        if (text == null || text.isBlank()) return Collections.emptyList();
        return Arrays.stream(text.split(","))
            .map(String::trim)
            .filter(s -> !s.isBlank())
            .collect(Collectors.toList());
    }
}
