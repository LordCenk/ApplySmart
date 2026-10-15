package com.shashank.jobautomation.service.matching;

import com.shashank.jobautomation.constant.MatchLevel;
import com.shashank.jobautomation.dto.response.AtsMatchResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AtsScoringServiceTest {

    private AtsScoringService atsScoringService;

    @BeforeEach
    void setUp() {
        KeywordSimilarityService keywordSimilarityService = new KeywordSimilarityService();
        atsScoringService = new AtsScoringService(keywordSimilarityService);
    }

    @Test
    @DisplayName("Should assign EXCELLENT match level when candidate has high skill overlap and experience")
    void shouldScoreHighMatchForStrongCandidate() {
        Set<String> resumeSkills = Set.of("Java", "Spring Boot", "React", "Docker", "AWS", "PostgreSQL");
        String resumeText = "Senior Java Engineer with 6 years building microservices with Spring Boot, Docker, and AWS.";
        Double candidateExp = 6.0;

        Set<String> jdSkills = Set.of("Java", "Spring Boot", "Docker", "AWS");
        String jdText = "We are seeking a Senior Java Engineer experienced in Spring Boot, Docker, and AWS cloud deployments.";
        Integer requiredExp = 5;

        AtsMatchResponse response = atsScoringService.evaluateMatch(
            resumeSkills, resumeText, candidateExp,
            jdSkills, jdText, requiredExp
        );

        assertNotNull(response);
        assertTrue(response.getOverallScore() >= 80.0, "Score should be >= 80%");
        assertEquals(MatchLevel.EXCELLENT, response.getMatchLevel());
        assertEquals(4, response.getMatchedSkills().size());
        assertTrue(response.getMissingSkills().isEmpty(), "No skills should be missing");
        assertEquals(100.0, response.getSkillScore());
        assertEquals(100.0, response.getExperienceScore());
    }

    @Test
    @DisplayName("Should identify missing skills and generate actionable recommendations for candidate with skill gaps")
    void shouldIdentifyMissingSkillsForGapCandidate() {
        Set<String> resumeSkills = Set.of("JavaScript", "HTML", "CSS");
        String resumeText = "Frontend Developer building responsive web interfaces using JavaScript, HTML, and CSS.";
        Double candidateExp = 2.0;

        Set<String> jdSkills = Set.of("Java", "Spring Boot", "Kubernetes", "AWS", "PostgreSQL");
        String jdText = "Backend Engineer needed with strong Java, Spring Boot, Kubernetes, AWS, and PostgreSQL experience.";
        Integer requiredExp = 4;

        AtsMatchResponse response = atsScoringService.evaluateMatch(
            resumeSkills, resumeText, candidateExp,
            jdSkills, jdText, requiredExp
        );

        assertNotNull(response);
        assertTrue(response.getOverallScore() < 50.0, "Score should be low for completely disjoint skills");
        assertEquals(MatchLevel.LOW, response.getMatchLevel());
        assertEquals(5, response.getMissingSkills().size());
        assertTrue(response.getMatchedSkills().isEmpty());

        // Verify actionable recommendations
        assertFalse(response.getRecommendations().isEmpty(), "Recommendations should be provided");
        assertTrue(response.getRecommendations().stream().anyMatch(r -> r.contains("Add missing key skills")),
            "Should recommend adding missing skills");
    }
}
