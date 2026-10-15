package com.shashank.jobautomation.service.jobs;

import com.shashank.jobautomation.constant.JobType;
import com.shashank.jobautomation.dto.response.ParsedJobResponse;
import com.shashank.jobautomation.repository.SkillRepository;
import com.shashank.jobautomation.service.parser.ResumeStructureParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class JobDescriptionParserTest {

    @Mock
    private SkillRepository skillRepository;

    private JobDescriptionParser jobDescriptionParser;

    @BeforeEach
    void setUp() {
        lenient().when(skillRepository.findAll()).thenReturn(Collections.emptyList());
        ResumeStructureParser structureParser = new ResumeStructureParser(skillRepository);
        jobDescriptionParser = new JobDescriptionParser(structureParser);
    }

    @Test
    @DisplayName("Should parse salary, experience, required and preferred skills, degree, and duties from Job Description")
    void shouldExtractAllStructuredFieldsFromJobDescription() {
        String sampleJd = """
            Senior Backend Engineer at Netflix
            Location: Remote (US) | Full-time
            Compensation: $150,000 - $210,000 / year
            
            OVERVIEW
            We are looking for a Senior Backend Engineer to join our Core Media Platform team.
            
            RESPONSIBILITIES
            • Design and implement high-throughput REST APIs and microservices.
            • Collaborate with cross-functional product and engineering teams.
            • Mentor junior engineers and champion clean code practices.
            
            REQUIREMENTS
            • Bachelor's Degree in Computer Science or equivalent practical experience.
            • Minimum 5+ years of software engineering experience.
            • Production experience with Java and Spring Boot.
            • Hands-on proficiency with Docker and PostgreSQL.
            
            PREFERRED QUALIFICATIONS
            • Experience with Kubernetes and AWS cloud infrastructure.
            • Familiarity with Kafka or RabbitMQ event streaming.
            
            BENEFITS
            • Comprehensive health, dental, and vision insurance.
            • Flexible PTO and 401(k) matching.
            """;

        ParsedJobResponse parsed = jobDescriptionParser.parseJobDescription(sampleJd);

        assertNotNull(parsed);
        // Job & Company
        assertTrue(parsed.getDetectedJobTitle().contains("Senior Backend Engineer"));
        assertEquals("Netflix", parsed.getDetectedCompany());
        assertEquals("REMOTE", parsed.getWorkMode());
        assertEquals(JobType.FULL_TIME, parsed.getJobType());

        // Compensation
        assertEquals(150000.0, parsed.getMinSalary());
        assertEquals(210000.0, parsed.getMaxSalary());
        assertEquals("USD", parsed.getCurrency());
        assertEquals("ANNUAL", parsed.getSalaryPeriod());

        // Experience & Degree
        assertEquals(5, parsed.getExperienceRequiredYears());
        assertNotNull(parsed.getRequiredDegree());
        assertTrue(parsed.getRequiredDegree().contains("Bachelor"));

        // Skills (Mandatory vs. Preferred)
        assertTrue(parsed.getRequiredSkills().contains("Java"), "Required skills should include Java");
        assertTrue(parsed.getRequiredSkills().contains("Spring Boot"), "Required skills should include Spring Boot");
        assertTrue(parsed.getRequiredSkills().contains("Docker"), "Required skills should include Docker");
        assertTrue(parsed.getRequiredSkills().contains("PostgreSQL"), "Required skills should include PostgreSQL");

        assertTrue(parsed.getPreferredSkills().contains("Kubernetes"), "Preferred skills should include Kubernetes");
        assertTrue(parsed.getPreferredSkills().contains("AWS"), "Preferred skills should include AWS");

        // Responsibilities & Qualifications
        assertFalse(parsed.getResponsibilities().isEmpty(), "Responsibilities bullets should be extracted");
        assertTrue(parsed.getResponsibilities().size() >= 2);
        assertFalse(parsed.getQualifications().isEmpty(), "Qualifications bullets should be extracted");
        assertFalse(parsed.getBenefits().isEmpty(), "Benefits bullets should be extracted");
    }

    @Test
    @DisplayName("Should parse shorthand salary with k suffix e.g. $120k - $160k")
    void shouldExtractSalaryWithKSuffix() {
        String jd = """
            Software Engineer
            Salary: $120k - $160k / year
            Requirements:
            At least 3 years experience with Python and Django.
            """;

        JobDescriptionParser.SalaryInfo salary = jobDescriptionParser.extractSalary(jd);
        assertEquals(120000.0, salary.min);
        assertEquals(160000.0, salary.max);
        assertEquals("USD", salary.currency);
        assertEquals("ANNUAL", salary.period);
    }
}
