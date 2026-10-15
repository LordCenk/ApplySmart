package com.shashank.jobautomation.service.parser;

import com.shashank.jobautomation.dto.response.DocumentParseResult;
import com.shashank.jobautomation.dto.response.ParsedResumeResponse;
import com.shashank.jobautomation.entity.Skill;
import com.shashank.jobautomation.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ResumeStructureParser {

    private final SkillRepository skillRepository;

    public ResumeStructureParser(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    // Common Section Header Patterns
    private static final Pattern SECTION_HEADER_PATTERN = Pattern.compile(
        "(?i)^\\s*(SUMMARY|PROFESSIONAL SUMMARY|EXECUTIVE SUMMARY|OBJECTIVE|ABOUT ME|" +
        "EXPERIENCE|WORK EXPERIENCE|PROFESSIONAL EXPERIENCE|EMPLOYMENT HISTORY|WORK HISTORY|" +
        "EDUCATION|ACADEMIC BACKGROUND|ACADEMICS|" +
        "SKILLS|TECHNICAL SKILLS|CORE COMPETENCIES|KEY SKILLS|TECHNOLOGIES|" +
        "PROJECTS|KEY PROJECTS|PERSONAL PROJECTS|" +
        "CERTIFICATIONS|CERTIFICATES|LICENSES|" +
        "PUBLICATIONS|AWARDS|ACHIEVEMENTS|HONORS)\\s*[:\\-]?\\s*$",
        Pattern.MULTILINE
    );

    // Email Pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}"
    );

    // Phone Pattern (Handles US, International, spaces, dashes, dots, brackets)
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "(?:\\+?\\d{1,3}[-\\s.]?)?\\(?\\d{3}\\)?[-\\s.]?\\d{3}[-\\s.]?\\d{4}|\\+?\\d{1,4}[-\\s.]?\\d{10}"
    );

    // LinkedIn URL Pattern
    private static final Pattern LINKEDIN_PATTERN = Pattern.compile(
        "(https?://(?:www\\.)?linkedin\\.com/in/[a-zA-Z0-9_-]+/?)"
    );

    // GitHub URL Pattern
    private static final Pattern GITHUB_PATTERN = Pattern.compile(
        "(https?://(?:www\\.)?github\\.com/[a-zA-Z0-9_-]+/?)"
    );

    // Portfolio / Generic URL Pattern
    private static final Pattern URL_PATTERN = Pattern.compile(
        "https?://(?:www\\.)?[-a-zA-Z0-9@:%._+~#=]{1,256}\\.[a-zA-Z0-9()]{1,6}\\b(?:[-a-zA-Z0-9()@:%_+.~#?&/=]*)"
    );

    // Date Range Pattern for experience estimation (e.g., 2018 - 2022, Jan 2020 - Present)
    private static final Pattern YEAR_PATTERN = Pattern.compile("\\b(19\\d{2}|20\\d{2})\\b");

    // Standard baseline technical dictionary to supplement database skills
    private static final List<String> BASELINE_SKILLS = List.of(
        "Java", "Python", "JavaScript", "TypeScript", "C++", "C#", "Go", "Golang", "Rust", "PHP", "Ruby", "Swift", "Kotlin",
        "Spring", "Spring Boot", "Spring MVC", "Spring Security", "Hibernate", "JPA", "Microservices", "REST API", "GraphQL",
        "React", "React.js", "Angular", "Vue.js", "Next.js", "Node.js", "Express.js", "Redux", "HTML5", "CSS3", "Tailwind CSS",
        "SQL", "PostgreSQL", "MySQL", "Oracle", "MongoDB", "Redis", "Elasticsearch", "Cassandra", "DynamoDB",
        "AWS", "Amazon Web Services", "Azure", "Google Cloud", "GCP", "Docker", "Kubernetes", "CI/CD", "Jenkins", "Git", "GitHub", "Linux",
        "Agile", "Scrum", "Jira", "Unit Testing", "JUnit", "Mockito", "Selenium", "Kafka", "RabbitMQ", "Apache Spark"
    );

    /**
     * Parses a raw DocumentParseResult into a fully structured ParsedResumeResponse.
     */
    public ParsedResumeResponse extractStructure(DocumentParseResult parseResult) {
        String rawText = parseResult.getText();
        if (rawText == null || rawText.isBlank()) {
            return ParsedResumeResponse.builder()
                .rawText("")
                .extractionMethod(parseResult.getParserUsed())
                .pageCount(parseResult.getPageCount())
                .build();
        }

        Map<String, String> sections = extractSections(rawText);
        String email = extractEmail(rawText);
        String phone = extractPhone(rawText);
        String linkedin = extractLinkedIn(rawText);
        String github = extractGithub(rawText);
        String portfolio = extractPortfolio(rawText, linkedin, github);
        String candidateName = extractCandidateName(rawText, email);
        Set<String> skills = extractSkills(rawText, sections);
        Double yearsOfExp = estimateYearsOfExperience(sections.getOrDefault("EXPERIENCE", rawText));

        String summary = sections.getOrDefault("SUMMARY", "");
        List<String> experienceList = splitSectionIntoItems(sections.getOrDefault("EXPERIENCE", ""));
        List<String> educationList = splitSectionIntoItems(sections.getOrDefault("EDUCATION", ""));
        List<String> projectsList = splitSectionIntoItems(sections.getOrDefault("PROJECTS", ""));
        List<String> certsList = splitSectionIntoItems(sections.getOrDefault("CERTIFICATIONS", ""));

        return ParsedResumeResponse.builder()
            .candidateName(candidateName)
            .email(email)
            .phone(phone)
            .linkedinUrl(linkedin)
            .githubUrl(github)
            .portfolioUrl(portfolio)
            .summary(summary)
            .skills(skills)
            .education(educationList)
            .experience(experienceList)
            .projects(projectsList)
            .certifications(certsList)
            .yearsOfExperience(yearsOfExp)
            .sections(sections)
            .rawText(rawText)
            .extractionMethod(parseResult.getParserUsed())
            .pageCount(parseResult.getPageCount())
            .build();
    }

    /**
     * Segments the resume text into logical sections based on section headings.
     */
    public Map<String, String> extractSections(String text) {
        Map<String, String> sections = new LinkedHashMap<>();
        Matcher matcher = SECTION_HEADER_PATTERN.matcher(text);

        List<int[]> matches = new ArrayList<>();
        List<String> headerNames = new ArrayList<>();

        while (matcher.find()) {
            matches.add(new int[]{matcher.start(), matcher.end()});
            headerNames.add(normalizeSectionName(matcher.group(1)));
        }

        if (matches.isEmpty()) {
            sections.put("BODY", text.trim());
            return sections;
        }

        // Text before the first heading is Header / Contact Info
        if (matches.get(0)[0] > 0) {
            String headerBlock = text.substring(0, matches.get(0)[0]).trim();
            if (!headerBlock.isBlank()) {
                sections.put("HEADER", headerBlock);
            }
        }

        for (int i = 0; i < matches.size(); i++) {
            int start = matches.get(i)[1];
            int end = (i + 1 < matches.size()) ? matches.get(i + 1)[0] : text.length();
            String sectionBody = text.substring(start, end).trim();
            String name = headerNames.get(i);
            sections.merge(name, sectionBody, (oldVal, newVal) -> oldVal + "\n\n" + newVal);
        }

        return sections;
    }

    private String normalizeSectionName(String raw) {
        String clean = raw.trim().toUpperCase();
        if (clean.contains("SUMMARY") || clean.contains("OBJECTIVE") || clean.contains("ABOUT")) return "SUMMARY";
        if (clean.contains("EXPERIENCE") || clean.contains("EMPLOYMENT") || clean.contains("WORK HISTORY")) return "EXPERIENCE";
        if (clean.contains("EDUCATION") || clean.contains("ACADEMIC")) return "EDUCATION";
        if (clean.contains("SKILL") || clean.contains("COMPETENC") || clean.contains("TECHNOLOG")) return "SKILLS";
        if (clean.contains("PROJECT")) return "PROJECTS";
        if (clean.contains("CERTIF") || clean.contains("LICENSE")) return "CERTIFICATIONS";
        if (clean.contains("AWARD") || clean.contains("ACHIEVE") || clean.contains("HONOR")) return "AWARDS";
        return clean;
    }

    public String extractEmail(String text) {
        Matcher matcher = EMAIL_PATTERN.matcher(text);
        return matcher.find() ? matcher.group(0).trim() : null;
    }

    public String extractPhone(String text) {
        Matcher matcher = PHONE_PATTERN.matcher(text);
        if (matcher.find()) {
            String p = matcher.group(0).trim();
            // Basic sanity check: phone must have at least 7 digits
            long digitCount = p.chars().filter(Character::isDigit).count();
            if (digitCount >= 7 && digitCount <= 15) {
                return p;
            }
        }
        return null;
    }

    public String extractLinkedIn(String text) {
        Matcher matcher = LINKEDIN_PATTERN.matcher(text);
        return matcher.find() ? matcher.group(1).trim() : null;
    }

    public String extractGithub(String text) {
        Matcher matcher = GITHUB_PATTERN.matcher(text);
        return matcher.find() ? matcher.group(1).trim() : null;
    }

    public String extractPortfolio(String text, String linkedin, String github) {
        Matcher matcher = URL_PATTERN.matcher(text);
        while (matcher.find()) {
            String url = matcher.group(0).trim();
            if ((linkedin == null || !url.contains("linkedin.com")) &&
                (github == null || !url.contains("github.com"))) {
                return url;
            }
        }
        return null;
    }

    /**
     * Extracts candidate name from the top lines of the resume.
     */
    public String extractCandidateName(String text, String email) {
        String[] lines = text.split("\\r?\\n");
        for (int i = 0; i < Math.min(lines.length, 6); i++) {
            String line = lines[i].trim();
            if (line.isBlank() || line.length() < 2 || line.length() > 50) continue;
            // Skip lines that have contact info or section headers
            if (line.contains("@") || line.matches(".*\\d{3,}.*") || line.toLowerCase().contains("resume") ||
                line.toLowerCase().contains("curriculum vitae") || line.contains("http") || line.contains("www.")) {
                continue;
            }
            // Candidate name is usually a 2-4 word string composed of letters
            if (line.matches("^[A-Za-z]+(?:\\s+[A-Za-z]+){1,3}$")) {
                return line;
            }
        }
        // Fallback: If no name found from top lines, attempt to derive from email prefix
        if (email != null && email.contains("@")) {
            String prefix = email.substring(0, email.indexOf("@")).replaceAll("[0-9._-]", " ").trim();
            if (prefix.length() > 2) {
                return capitalizeWords(prefix);
            }
        }
        return "Unknown Candidate";
    }

    /**
     * Extracts skills from the document using word-boundary matching against the database taxonomy and baseline dictionary.
     */
    public Set<String> extractSkills(String rawText, Map<String, String> sections) {
        Set<String> extractedSkills = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

        // Prioritize skills explicitly listed under the SKILLS section if available
        String skillsSection = sections.getOrDefault("SKILLS", "");
        String combinedSearchText = (skillsSection + "\n" + rawText).toLowerCase();

        // 1. Gather all skill names from DB if available, fallback to baseline
        Set<String> searchCatalog = new HashSet<>(BASELINE_SKILLS);
        try {
            List<Skill> dbSkills = skillRepository.findAll();
            for (Skill s : dbSkills) {
                searchCatalog.add(s.getName());
            }
        } catch (Exception e) {
            log.warn("Database skill repository lookup failed, using baseline dictionary: {}", e.getMessage());
        }

        // 2. Perform word-boundary match for each skill in catalog
        for (String skill : searchCatalog) {
            String regex = "\\b" + Pattern.quote(skill.toLowerCase()) + "\\b";
            if (Pattern.compile(regex).matcher(combinedSearchText).find()) {
                extractedSkills.add(skill);
            }
        }

        return extractedSkills;
    }

    /**
     * Estimates total career years from date ranges in the experience section.
     */
    public Double estimateYearsOfExperience(String experienceText) {
        Matcher matcher = YEAR_PATTERN.matcher(experienceText);
        List<Integer> years = new ArrayList<>();
        int currentYear = LocalDate.now().getYear();

        while (matcher.find()) {
            int y = Integer.parseInt(matcher.group(1));
            // Only consider plausible career start years (last 35 years)
            if (y >= (currentYear - 35) && y <= currentYear) {
                years.add(y);
            }
        }

        if (years.isEmpty()) {
            return 0.0;
        }

        int minYear = Collections.min(years);
        int maxYear = experienceText.toLowerCase().contains("present") || experienceText.toLowerCase().contains("current")
            ? currentYear
            : Collections.max(years);

        int span = maxYear - minYear;
        return span >= 0 ? (double) span : 0.0;
    }

    private List<String> splitSectionIntoItems(String sectionText) {
        if (sectionText.isBlank()) return Collections.emptyList();
        String[] rawItems = sectionText.split("\\n(?=[•\\-\\*\\d+\\.]|\\s{2,})|\\n\\n+");
        return Arrays.stream(rawItems)
            .map(String::trim)
            .filter(item -> !item.isBlank() && item.length() > 5)
            .collect(Collectors.toList());
    }

    private String capitalizeWords(String input) {
        String[] words = input.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.isBlank()) {
                sb.append(Character.toUpperCase(w.charAt(0)))
                  .append(w.substring(1).toLowerCase())
                  .append(" ");
            }
        }
        return sb.toString().trim();
    }
}
