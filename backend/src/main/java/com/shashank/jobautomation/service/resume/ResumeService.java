package com.shashank.jobautomation.service.resume;

import com.shashank.jobautomation.constant.SkillCategory;
import com.shashank.jobautomation.dto.response.DocumentParseResult;
import com.shashank.jobautomation.dto.response.ParsedResumeResponse;
import com.shashank.jobautomation.dto.response.ResumeResponse;
import com.shashank.jobautomation.entity.Resume;
import com.shashank.jobautomation.entity.Skill;
import com.shashank.jobautomation.entity.User;
import com.shashank.jobautomation.exception.ResourceNotFoundException;
import com.shashank.jobautomation.repository.ResumeRepository;
import com.shashank.jobautomation.repository.SkillRepository;
import com.shashank.jobautomation.service.auth.AuthService;
import com.shashank.jobautomation.service.parser.DocumentParserService;
import com.shashank.jobautomation.service.parser.ResumeStructureParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final SkillRepository skillRepository;
    private final AuthService authService;
    private final DocumentParserService documentParserService;
    private final ResumeStructureParser structureParser;

    @Value("${app.upload.dir.resumes:uploads/resumes}")
    private String uploadDir;

    /**
     * Uploads, extracts text/skills, stores file physically on disk, and persists Resume entity.
     */
    @Transactional
    public ResumeResponse uploadAndProcessResume(MultipartFile file, String title, boolean isPrimary) throws IOException {
        User user = authService.getCurrentUser();
        String originalFilename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume.pdf";

        // 1. Ensure storage directory exists
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // 2. Save physical file to disk with unique prefix
        String storedFilename = UUID.randomUUID() + "_" + originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");
        Path filePath = uploadPath.resolve(storedFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        log.info("Saved resume physical file to: {}", filePath.toAbsolutePath());

        // 3. Parse raw document text & structure
        DocumentParseResult rawResult = documentParserService.parseDocument(file);
        ParsedResumeResponse structured = structureParser.extractStructure(rawResult);

        // 4. Map and persist skills
        Set<Skill> associatedSkills = new HashSet<>();
        for (String skillName : structured.getSkills()) {
            Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                .orElseGet(() -> skillRepository.save(
                    Skill.builder()
                        .name(skillName)
                        .category(SkillCategory.OTHER)
                        .description("Discovered from resume upload")
                        .build()
                ));
            associatedSkills.add(skill);
        }

        // 5. If this is primary, clear previous primary flags for this user
        if (isPrimary) {
            clearPrimaryResume(user.getId());
        } else {
            // If user has no existing primary resume, make this the primary by default
            if (resumeRepository.findByUserIdAndIsPrimaryTrue(user.getId()).isEmpty()) {
                isPrimary = true;
            }
        }

        String finalTitle = (title != null && !title.isBlank())
            ? title
            : (structured.getCandidateName() != null ? structured.getCandidateName() + " - " + originalFilename : originalFilename);

        // 6. Build and persist Resume entity
        Resume resume = Resume.builder()
            .user(user)
            .title(finalTitle)
            .fileName(originalFilename)
            .filePath(filePath.toString())
            .fileType(rawResult.getContentType())
            .fileSize(file.getSize())
            .parsedContent(rawResult.getText())
            .summary(structured.getSummary())
            .yearsOfExperience(structured.getYearsOfExperience())
            .isPrimary(isPrimary)
            .skills(associatedSkills)
            .build();

        Resume saved = resumeRepository.save(resume);
        log.info("Successfully persisted Resume entity id={} for user='{}'", saved.getId(), user.getEmail());

        return mapToResponse(saved);
    }

    /**
     * Lists all resumes uploaded by the current user.
     */
    @Transactional(readOnly = true)
    public List<ResumeResponse> getCurrentUserResumes() {
        User user = authService.getCurrentUser();
        return resumeRepository.findAllByUserId(user.getId()).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Retrieves resume by ID with security check.
     */
    @Transactional(readOnly = true)
    public ResumeResponse getResumeById(Long id) {
        User user = authService.getCurrentUser();
        Resume resume = resumeRepository.findByIdAndUserId(id, user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + id));
        return mapToResponse(resume);
    }

    /**
     * Sets a specific resume as the primary resume.
     */
    @Transactional
    public ResumeResponse setPrimaryResume(Long id) {
        User user = authService.getCurrentUser();
        Resume resume = resumeRepository.findByIdAndUserId(id, user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + id));

        clearPrimaryResume(user.getId());
        resume.setPrimary(true);
        Resume updated = resumeRepository.save(resume);
        return mapToResponse(updated);
    }

    /**
     * Deletes a resume entity and cleans up physical file on disk.
     */
    @Transactional
    public void deleteResume(Long id) {
        User user = authService.getCurrentUser();
        Resume resume = resumeRepository.findByIdAndUserId(id, user.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + id));

        try {
            Files.deleteIfExists(Paths.get(resume.getFilePath()));
        } catch (Exception e) {
            log.warn("Could not delete physical resume file: {}", resume.getFilePath());
        }

        resumeRepository.delete(resume);
        log.info("Deleted resume id={}", id);
    }

    private void clearPrimaryResume(Long userId) {
        resumeRepository.findByUserIdAndIsPrimaryTrue(userId).ifPresent(r -> {
            r.setPrimary(false);
            resumeRepository.save(r);
        });
    }

    public ResumeResponse mapToResponse(Resume resume) {
        Set<String> skillNames = resume.getSkills().stream()
            .map(Skill::getName)
            .collect(Collectors.toSet());

        return ResumeResponse.builder()
            .id(resume.getId())
            .title(resume.getTitle())
            .fileName(resume.getFileName())
            .filePath(resume.getFilePath())
            .fileType(resume.getFileType())
            .fileSize(resume.getFileSize())
            .summary(resume.getSummary())
            .yearsOfExperience(resume.getYearsOfExperience())
            .isPrimary(resume.isPrimary())
            .skills(skillNames)
            .createdAt(resume.getCreatedAt())
            .updatedAt(resume.getUpdatedAt())
            .build();
    }
}
