package com.shashank.jobautomation.service.parser;

import com.shashank.jobautomation.dto.response.ParsedResumeResponse;
import com.shashank.jobautomation.repository.SkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumeParserServiceTest {

    @Mock
    private SkillRepository skillRepository;

    private ResumeParserService resumeParserService;

    @BeforeEach
    void setUp() {
        when(skillRepository.findAll()).thenReturn(Collections.emptyList());
        ResumeStructureParser structureParser = new ResumeStructureParser(skillRepository);
        DocumentParserService documentParserService = new DocumentParserService(null);
        resumeParserService = new ResumeParserService(documentParserService, structureParser);
    }

    @Test
    @DisplayName("Should accurately parse structured fields, skills, contact info, and sections from resume text")
    void shouldExtractStructuredContentFromResumeText() {
        String sampleResume = """
            John Doe
            john.doe@example.com | +1 (555) 234-5678 | https://www.linkedin.com/in/johndoe | https://github.com/johndoe
            San Francisco, CA
            
            SUMMARY
            Experienced Full Stack Software Engineer with a passion for building scalable cloud applications.
            
            TECHNICAL SKILLS
            Languages & Frameworks: Java, Spring Boot, React, TypeScript, Node.js, Python
            Databases: PostgreSQL, Redis, MySQL
            Cloud & DevOps: Docker, Kubernetes, AWS, CI/CD, Git
            
            EXPERIENCE
            Senior Software Engineer | Acme Corporation | 2021 - Present
            • Architected microservices using Java and Spring Boot handling 10M daily transactions.
            • Migrated frontend applications to React and TypeScript.
            • Containerized legacy workloads using Docker and Kubernetes on AWS.
            
            Software Engineer | Beta Startup | 2018 - 2021
            • Built RESTful APIs using Node.js and PostgreSQL.
            • Implemented automated CI/CD deployment pipelines using Git and Jenkins.
            
            EDUCATION
            Bachelor of Science in Computer Science | Tech University | 2014 - 2018
            """;

        ParsedResumeResponse response = resumeParserService.parseResumeText(sampleResume);

        assertNotNull(response);
        assertEquals("John Doe", response.getCandidateName());
        assertEquals("john.doe@example.com", response.getEmail());
        assertTrue(response.getPhone().contains("555"));
        assertEquals("https://www.linkedin.com/in/johndoe", response.getLinkedinUrl());
        assertEquals("https://github.com/johndoe", response.getGithubUrl());

        // Skills assertions
        assertTrue(response.getSkills().contains("Java"), "Should contain Java");
        assertTrue(response.getSkills().contains("Spring Boot"), "Should contain Spring Boot");
        assertTrue(response.getSkills().contains("React"), "Should contain React");
        assertTrue(response.getSkills().contains("Docker"), "Should contain Docker");
        assertTrue(response.getSkills().contains("AWS"), "Should contain AWS");
        assertTrue(response.getSkills().contains("PostgreSQL"), "Should contain PostgreSQL");
        assertTrue(response.getSkills().contains("Kubernetes"), "Should contain Kubernetes");

        // Sections assertions
        assertTrue(response.getSections().containsKey("SUMMARY"));
        assertTrue(response.getSections().containsKey("SKILLS"));
        assertTrue(response.getSections().containsKey("EXPERIENCE"));
        assertTrue(response.getSections().containsKey("EDUCATION"));

        // Experience estimation (from 2018 to Present)
        assertTrue(response.getYearsOfExperience() >= 5.0, "Years of experience should be estimated from 2018 to present");
    }
}
