package com.shashank.jobautomation.service.jobs;

import com.shashank.jobautomation.constant.SkillCategory;
import com.shashank.jobautomation.dto.request.JobRequest;
import com.shashank.jobautomation.dto.response.JobResponse;
import com.shashank.jobautomation.dto.response.ParsedJobResponse;
import com.shashank.jobautomation.entity.JobDescription;
import com.shashank.jobautomation.entity.Skill;
import com.shashank.jobautomation.entity.User;
import com.shashank.jobautomation.exception.ResourceNotFoundException;
import com.shashank.jobautomation.repository.JobRepository;
import com.shashank.jobautomation.repository.SkillRepository;
import com.shashank.jobautomation.service.auth.AuthService;
import com.shashank.jobautomation.service.parser.ResumeStructureParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
public class JobService {

    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;
    private final AuthService authService;
    private final ResumeStructureParser structureParser;
    private final JobDescriptionParser jobDescriptionParser;

    public JobService(
        JobRepository jobRepository,
        SkillRepository skillRepository,
        AuthService authService,
        ResumeStructureParser structureParser,
        JobDescriptionParser jobDescriptionParser
    ) {
        this.jobRepository = jobRepository;
        this.skillRepository = skillRepository;
        this.authService = authService;
        this.structureParser = structureParser;
        this.jobDescriptionParser = jobDescriptionParser;
    }

    @Transactional
    public JobResponse createJobDescription(JobRequest request) {
        User user = authService.getCurrentUser();

        // Parse structured JD intelligence from raw content
        ParsedJobResponse parsed = jobDescriptionParser.parseJobDescription(request.getRawContent());

        // 1. Combine user-provided skills with auto-extracted required skills
        Set<String> discoveredSkills = new HashSet<>(parsed.getRequiredSkills());
        if (request.getSkills() != null) {
            discoveredSkills.addAll(request.getSkills());
        }

        // 2. Associate / persist Skill entities
        Set<Skill> skillEntities = new HashSet<>();
        for (String skillName : discoveredSkills) {
            Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                .orElseGet(() -> skillRepository.save(
                    Skill.builder()
                        .name(skillName)
                        .category(SkillCategory.OTHER)
                        .description("Discovered from Job Description")
                        .build()
                ));
            skillEntities.add(skill);
        }

        // 3. Fallbacks for salary, experience, and location if not explicitly provided
        Double minSalary = request.getMinSalary() != null ? request.getMinSalary() : parsed.getMinSalary();
        Double maxSalary = request.getMaxSalary() != null ? request.getMaxSalary() : parsed.getMaxSalary();
        String currency = request.getCurrency() != null ? request.getCurrency() : parsed.getCurrency();
        Integer experienceYears = request.getExperienceRequiredYears() != null ? request.getExperienceRequiredYears() : parsed.getExperienceRequiredYears();
        String location = (request.getLocation() != null && !request.getLocation().isBlank()) ? request.getLocation() : parsed.getWorkMode();

        // 4. Build and save JobDescription entity
        JobDescription jd = JobDescription.builder()
            .user(user)
            .jobTitle(request.getJobTitle())
            .companyName(request.getCompanyName())
            .location(location)
            .jobType(request.getJobType())
            .jobUrl(request.getJobUrl())
            .rawContent(request.getRawContent())
            .parsedRequirements(parsed.getCleanSummary())
            .minSalary(minSalary)
            .maxSalary(maxSalary)
            .currency(currency)
            .experienceRequiredYears(experienceYears)
            .requiredSkills(skillEntities)
            .build();

        JobDescription saved = jobRepository.save(jd);
        log.info("Saved JobDescription id={} for company='{}', title='{}', user='{}'",
            saved.getId(), saved.getCompanyName(), saved.getJobTitle(), user.getEmail());

        return mapToResponse(saved);
    }

    /**
     * Parse raw JD text directly on the fly without saving to database.
     */
    public ParsedJobResponse parseJobText(String rawContent) {
        return jobDescriptionParser.parseJobDescription(rawContent);
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getCurrentUserJobs() {
        User user = authService.getCurrentUser();
        return jobRepository.findAllByUserId(user.getId()).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {
        User user = authService.getCurrentUser();
        JobDescription jd = jobRepository.findByIdAndUserId(id, user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Job description not found with id: " + id));
        return mapToResponse(jd);
    }

    @Transactional
    public JobResponse updateJob(Long id, JobRequest request) {
        User user = authService.getCurrentUser();
        JobDescription jd = jobRepository.findByIdAndUserId(id, user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Job description not found with id: " + id));

        jd.setJobTitle(request.getJobTitle());
        jd.setCompanyName(request.getCompanyName());
        jd.setLocation(request.getLocation());
        jd.setJobType(request.getJobType());
        jd.setJobUrl(request.getJobUrl());
        jd.setRawContent(request.getRawContent());
        jd.setMinSalary(request.getMinSalary());
        jd.setMaxSalary(request.getMaxSalary());
        jd.setCurrency(request.getCurrency());
        if (request.getExperienceRequiredYears() != null) {
            jd.setExperienceRequiredYears(request.getExperienceRequiredYears());
        }

        JobDescription updated = jobRepository.save(jd);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteJob(Long id) {
        User user = authService.getCurrentUser();
        JobDescription jd = jobRepository.findByIdAndUserId(id, user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Job description not found with id: " + id));

        jobRepository.delete(jd);
        log.info("Deleted JobDescription id={}", id);
    }



    public JobResponse mapToResponse(JobDescription jd) {
        Set<String> skillNames = jd.getRequiredSkills().stream()
            .map(Skill::getName)
            .collect(Collectors.toSet());

        return JobResponse.builder()
            .id(jd.getId())
            .jobTitle(jd.getJobTitle())
            .companyName(jd.getCompanyName())
            .location(jd.getLocation())
            .jobType(jd.getJobType())
            .jobUrl(jd.getJobUrl())
            .rawContent(jd.getRawContent())
            .parsedRequirements(jd.getParsedRequirements())
            .minSalary(jd.getMinSalary())
            .maxSalary(jd.getMaxSalary())
            .currency(jd.getCurrency())
            .experienceRequiredYears(jd.getExperienceRequiredYears())
            .requiredSkills(skillNames)
            .createdAt(jd.getCreatedAt())
            .updatedAt(jd.getUpdatedAt())
            .build();
    }
}
