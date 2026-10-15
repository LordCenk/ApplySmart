package com.shashank.jobautomation.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParsedResumeResponse {

    private String candidateName;
    private String email;
    private String phone;
    private String linkedinUrl;
    private String githubUrl;
    private String portfolioUrl;
    private String summary;
    private Double yearsOfExperience;

    @Builder.Default
    private Set<String> skills = new LinkedHashSet<>();

    @Builder.Default
    private List<String> education = new ArrayList<>();

    @Builder.Default
    private List<String> experience = new ArrayList<>();

    @Builder.Default
    private List<String> projects = new ArrayList<>();

    @Builder.Default
    private List<String> certifications = new ArrayList<>();

    @Builder.Default
    private Map<String, String> sections = new LinkedHashMap<>();

    private String rawText;
    private String extractionMethod;
    private Integer pageCount;
}
