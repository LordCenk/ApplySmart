package com.shashank.jobautomation.service.matching;

import com.shashank.jobautomation.constant.MatchLevel;
import com.shashank.jobautomation.dto.response.AtsMatchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AtsScoringService {

    private final KeywordSimilarityService keywordSimilarityService;

    // Weights for composite ATS score calculation
    private static final double WEIGHT_SKILLS = 0.55;
    private static final double WEIGHT_KEYWORDS = 0.30;
    private static final double WEIGHT_EXPERIENCE = 0.15;

    /**
     * Computes the complete ATS match evaluation.
     */
    public AtsMatchResponse evaluateMatch(
        Set<String> resumeSkills,
        String resumeText,
        Double candidateYearsOfExp,
        Set<String> jdSkills,
        String jdText,
        Integer requiredYearsOfExp
    ) {
        // 1. Skill Gap & Overlap Analysis
        Set<String> normalizedResumeSkills = normalizeSkills(resumeSkills);
        Set<String> normalizedJdSkills = normalizeSkills(jdSkills);

        List<String> matchedSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();

        for (String jdSkill : normalizedJdSkills) {
            if (containsSkill(normalizedResumeSkills, jdSkill)) {
                matchedSkills.add(jdSkill);
            } else {
                missingSkills.add(jdSkill);
            }
        }

        List<String> additionalSkills = normalizedResumeSkills.stream()
            .filter(rs -> !containsSkill(normalizedJdSkills, rs))
            .collect(Collectors.toList());

        // 2. Skill Score Calculation
        double skillScore;
        if (!normalizedJdSkills.isEmpty()) {
            skillScore = ((double) matchedSkills.size() / normalizedJdSkills.size()) * 100.0;
        } else {
            // Fallback if no structured skills identified in JD
            skillScore = 70.0;
        }

        // 3. Keyword / TF-IDF Cosine Similarity
        double keywordScore = keywordSimilarityService.calculateCosineSimilarity(resumeText, jdText);

        // 4. Experience Fit Calculation
        double experienceScore = calculateExperienceScore(candidateYearsOfExp, requiredYearsOfExp);

        // 5. Composite Weighted Overall ATS Score
        double rawOverall = (skillScore * WEIGHT_SKILLS) +
                            (keywordScore * WEIGHT_KEYWORDS) +
                            (experienceScore * WEIGHT_EXPERIENCE);

        double overallScore = roundToOneDecimal(Math.max(0.0, Math.min(100.0, rawOverall)));
        skillScore = roundToOneDecimal(skillScore);
        keywordScore = roundToOneDecimal(keywordScore);
        experienceScore = roundToOneDecimal(experienceScore);

        // 6. Match Level
        MatchLevel matchLevel = determineMatchLevel(overallScore);

        // 7. Actionable Recommendations & ATS Summary
        List<String> recommendations = generateRecommendations(
            missingSkills, skillScore, keywordScore, experienceScore, candidateYearsOfExp, requiredYearsOfExp
        );

        String atsSummary = generateAtsSummary(overallScore, matchLevel, matchedSkills.size(), missingSkills.size());

        return AtsMatchResponse.builder()
            .overallScore(overallScore)
            .matchLevel(matchLevel)
            .skillScore(skillScore)
            .keywordScore(keywordScore)
            .experienceScore(experienceScore)
            .matchedSkills(matchedSkills)
            .missingSkills(missingSkills)
            .additionalSkills(additionalSkills)
            .candidateYearsOfExperience(candidateYearsOfExp != null ? candidateYearsOfExp : 0.0)
            .requiredYearsOfExperience(requiredYearsOfExp != null ? requiredYearsOfExp : 0)
            .recommendations(recommendations)
            .atsSummary(atsSummary)
            .build();
    }

    private double calculateExperienceScore(Double candidateYears, Integer requiredYears) {
        if (requiredYears == null || requiredYears <= 0) {
            return 100.0;
        }
        double candidate = (candidateYears != null) ? candidateYears : 0.0;
        if (candidate >= requiredYears) {
            return 100.0;
        }
        return (candidate / requiredYears) * 100.0;
    }

    private MatchLevel determineMatchLevel(double score) {
        if (score >= 80.0) return MatchLevel.EXCELLENT;
        if (score >= 65.0) return MatchLevel.GOOD;
        if (score >= 50.0) return MatchLevel.MODERATE;
        return MatchLevel.LOW;
    }

    private List<String> generateRecommendations(
        List<String> missingSkills,
        double skillScore,
        double keywordScore,
        double experienceScore,
        Double candidateYears,
        Integer requiredYears
    ) {
        List<String> tips = new ArrayList<>();

        if (!missingSkills.isEmpty()) {
            String topMissing = missingSkills.stream().limit(5).collect(Collectors.joining(", "));
            tips.add("Add missing key skills to your resume: " + topMissing + ".");
        }

        if (keywordScore < 50.0) {
            tips.add("Your resume has low terminology overlap with the job description. Incorporate phrases from the role's responsibilities into your project descriptions.");
        }

        if (experienceScore < 80.0 && requiredYears != null && requiredYears > 0) {
            tips.add(String.format(
                "The position asks for ~%d years of experience, while your timeline indicates ~%.1f years. Highlight project leadership or freelance engagements to demonstrate depth.",
                requiredYears, candidateYears != null ? candidateYears : 0.0
            ));
        }

        if (skillScore >= 80.0 && keywordScore >= 70.0) {
            tips.add("Strong alignment! Ensure your matched technical competencies are prominent in the top third of your resume for maximum recruiter engagement.");
        }

        return tips;
    }

    private String generateAtsSummary(double overallScore, MatchLevel level, int matchedCount, int missingCount) {
        return String.format(
            "Overall ATS Compatibility is %.1f%% (%s). Found %d matching skills and %d missing skill gaps.",
            overallScore, level.name(), matchedCount, missingCount
        );
    }

    private Set<String> normalizeSkills(Set<String> skills) {
        if (skills == null) return Collections.emptySet();
        return skills.stream()
            .map(String::trim)
            .filter(s -> !s.isBlank())
            .collect(Collectors.toCollection(() -> new TreeSet<>(String.CASE_INSENSITIVE_ORDER)));
    }

    private boolean containsSkill(Set<String> skills, String target) {
        if (skills.contains(target)) return true;
        for (String s : skills) {
            if (s.equalsIgnoreCase(target)) return true;
        }
        return false;
    }

    private double roundToOneDecimal(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}
