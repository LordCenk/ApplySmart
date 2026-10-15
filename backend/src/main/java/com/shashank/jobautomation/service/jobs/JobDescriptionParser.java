package com.shashank.jobautomation.service.jobs;

import com.shashank.jobautomation.constant.JobType;
import com.shashank.jobautomation.dto.response.ParsedJobResponse;
import com.shashank.jobautomation.service.parser.ResumeStructureParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
public class JobDescriptionParser {

    private final ResumeStructureParser structureParser;

    public JobDescriptionParser(ResumeStructureParser structureParser) {
        this.structureParser = structureParser;
    }

    // Section Header Patterns in JDs
    private static final Pattern JD_SECTION_PATTERN = Pattern.compile(
        "(?i)^\\s*(RESPONSIBILITIES|WHAT YOU(?:'LL| WILL) DO|KEY RESPONSIBILITIES|YOUR ROLE|CORE TASKS|DUTIES|WHAT YOU BRING|" +
        "REQUIREMENTS|MINIMUM REQUIREMENTS|BASIC QUALIFICATIONS|MINIMUM QUALIFICATIONS|WHAT WE(?:'RE| ARE) LOOKING FOR|WHO YOU ARE|" +
        "PREFERRED QUALIFICATIONS|NICE TO HAVE|BONUS POINTS|DESIRED SKILLS|DESIRED QUALIFICATIONS|PREFERRED SKILLS|ADDITIONAL QUALIFICATIONS|" +
        "BENEFITS|PERKS|WHAT WE OFFER|COMPENSATION & BENEFITS|WHY JOIN US|" +
        "ABOUT US|ABOUT THE COMPANY|WHO WE ARE|OVERVIEW|THE ROLE)\\s*[:\\-]?\\s*$",
        Pattern.MULTILINE
    );

    // Salary Range Patterns (e.g. $130,000 - $180,000, $130k - $180k, $75 - $95 / hr, ₹20,00,000 - ₹30,00,000)
    private static final Pattern SALARY_RANGE_PATTERN = Pattern.compile(
        "(?i)(?:(\\$|USD|€|EUR|£|GBP|₹|INR)\\s*)?(\\d{1,3}(?:,\\d{3})+|\\d{2,3}k?)\\s*(?:-|to|–|—)\\s*(?:(\\$|USD|€|EUR|£|GBP|₹|INR)\\s*)?(\\d{1,3}(?:,\\d{3})+|\\d{2,3}k?)(?:\\s*(?:/|per|a)\\s*(year|yr|annum|annual|hour|hr|month|mo))?"
    );

    // Single Salary Pattern (e.g. Salary: $150,000 / year)
    private static final Pattern SINGLE_SALARY_PATTERN = Pattern.compile(
        "(?i)(?:salary|compensation|base pay|pay rate)\\s*(?:range)?\\s*[:\\-]?\\s*(\\$|USD|€|EUR|£|GBP|₹|INR)?\\s*(\\d{1,3}(?:,\\d{3})+|\\d{2,3}k?)(?:\\s*(?:/|per|a)\\s*(year|yr|annum|annual|hour|hr|month|mo))?"
    );

    // Experience Range (e.g. 3-5 years of experience, 4+ years of experience)
    private static final Pattern EXP_RANGE_PATTERN = Pattern.compile(
        "(?i)(\\d{1,2})\\s*(?:-|to|–|—)\\s*(\\d{1,2})\\s*\\+?\\s*(?:years|yrs)(?:\\s+of)?(?:\\s+[a-zA-Z]+)*\\s+experience"
    );

    private static final Pattern EXP_SINGLE_PATTERN = Pattern.compile(
        "(?i)(?:minimum|at least|requir(?:e|ed)|with)?\\s*(\\d{1,2})\\+?\\s*(?:years|yrs)(?:\\s+of)?(?:\\s+[a-zA-Z]+)*\\s+experience"
    );

    // Work Mode Patterns
    private static final Pattern REMOTE_PATTERN = Pattern.compile("(?i)\\b(remote|work from home|wfh|anywhere|distributed team)\\b");
    private static final Pattern HYBRID_PATTERN = Pattern.compile("(?i)\\b(hybrid|flexible|in-office \\d+ days)\\b");
    private static final Pattern ON_SITE_PATTERN = Pattern.compile("(?i)\\b(on-site|onsite|in-person|in-office)\\b");

    // Job Type Patterns
    private static final Pattern FULL_TIME_PATTERN = Pattern.compile("(?i)\\b(full-time|full time|permanent)\\b");
    private static final Pattern PART_TIME_PATTERN = Pattern.compile("(?i)\\b(part-time|part time)\\b");
    private static final Pattern CONTRACT_PATTERN = Pattern.compile("(?i)\\b(contract|contractor|freelance|temporary)\\b");
    private static final Pattern INTERN_PATTERN = Pattern.compile("(?i)\\b(intern|internship|co-op)\\b");

    // Degree Patterns
    private static final Pattern DEGREE_PATTERN = Pattern.compile(
        "(?i)\\b(Bachelor(?:'s)?|B\\.S\\.|B\\.A\\.|BS|BA|Master(?:'s)?|M\\.S\\.|MS|MBA|Ph\\.?D\\.?|Doctorate)\\b"
    );

    /**
     * Parses raw Job Description text into structured requirements, compensation, and categorized skills.
     */
    public ParsedJobResponse parseJobDescription(String rawContent) {
        if (rawContent == null || rawContent.isBlank()) {
            return ParsedJobResponse.builder().build();
        }

        Map<String, String> sections = extractJdSections(rawContent);

        // 1. Detect Job Title & Company from Header or Content
        String detectedTitle = detectJobTitle(rawContent, sections);
        String detectedCompany = detectCompanyName(rawContent, sections);

        // 2. Extract Compensation (Min, Max, Currency, Period)
        SalaryInfo salaryInfo = extractSalary(rawContent);

        // 3. Extract Experience & Degrees
        Integer expYears = extractExperienceYears(rawContent, sections);
        String degree = extractDegree(rawContent);

        // 4. Extract Work Mode & Job Type
        String workMode = detectWorkMode(rawContent);
        JobType jobType = detectJobType(rawContent);

        // 5. Extract Categorized Skills (Mandatory vs. Preferred vs. General)
        String reqText = sections.getOrDefault("REQUIREMENTS", "");
        String prefText = sections.getOrDefault("PREFERRED", "");
        String respText = sections.getOrDefault("RESPONSIBILITIES", "");

        Set<String> requiredSkills = structureParser.extractSkills(reqText, Collections.emptyMap());
        Set<String> preferredSkills = structureParser.extractSkills(prefText, Collections.emptyMap());
        Set<String> allSkills = structureParser.extractSkills(rawContent, sections);

        // If requirements section was not explicitly broken out, all extracted skills count as required
        if (requiredSkills.isEmpty() && !allSkills.isEmpty()) {
            requiredSkills.addAll(allSkills);
            requiredSkills.removeAll(preferredSkills);
        }

        // 6. Split Responsibilities, Qualifications, and Benefits into list items
        List<String> responsibilities = splitIntoBullets(respText);
        List<String> qualifications = splitIntoBullets(reqText);
        List<String> benefits = splitIntoBullets(sections.getOrDefault("BENEFITS", ""));

        // 7. Clean summary paragraph
        String cleanSummary = generateCleanSummary(detectedTitle, detectedCompany, expYears, workMode, salaryInfo);

        return ParsedJobResponse.builder()
            .detectedJobTitle(detectedTitle)
            .detectedCompany(detectedCompany)
            .location(workMode)
            .workMode(workMode)
            .jobType(jobType)
            .minSalary(salaryInfo.min)
            .maxSalary(salaryInfo.max)
            .currency(salaryInfo.currency)
            .salaryPeriod(salaryInfo.period)
            .experienceRequiredYears(expYears)
            .requiredDegree(degree)
            .requiredSkills(requiredSkills)
            .preferredSkills(preferredSkills)
            .allSkills(allSkills)
            .responsibilities(responsibilities)
            .qualifications(qualifications)
            .benefits(benefits)
            .sections(sections)
            .cleanSummary(cleanSummary)
            .build();
    }

    /**
     * Splits JD text into logical sections based on headings.
     */
    public Map<String, String> extractJdSections(String text) {
        Map<String, String> sections = new LinkedHashMap<>();
        Matcher matcher = JD_SECTION_PATTERN.matcher(text);

        List<int[]> matches = new ArrayList<>();
        List<String> headers = new ArrayList<>();

        while (matcher.find()) {
            matches.add(new int[]{matcher.start(), matcher.end()});
            headers.add(normalizeJdHeader(matcher.group(1)));
        }

        if (matches.isEmpty()) {
            sections.put("BODY", text.trim());
            return sections;
        }

        if (matches.get(0)[0] > 0) {
            String headerBlock = text.substring(0, matches.get(0)[0]).trim();
            if (!headerBlock.isBlank()) {
                sections.put("OVERVIEW", headerBlock);
            }
        }

        for (int i = 0; i < matches.size(); i++) {
            int start = matches.get(i)[1];
            int end = (i + 1 < matches.size()) ? matches.get(i + 1)[0] : text.length();
            String body = text.substring(start, end).trim();
            String name = headers.get(i);
            sections.merge(name, body, (oldVal, newVal) -> oldVal + "\n\n" + newVal);
        }

        return sections;
    }

    private String normalizeJdHeader(String raw) {
        String upper = raw.trim().toUpperCase();
        if (upper.contains("RESPONSIBIL") || upper.contains("WHAT YOU") || upper.contains("DUTIES") || upper.contains("ROLE")) return "RESPONSIBILITIES";
        if (upper.contains("PREFERRED") || upper.contains("NICE TO") || upper.contains("BONUS") || upper.contains("DESIRED")) return "PREFERRED";
        if (upper.contains("REQUIRE") || upper.contains("QUALIF") || upper.contains("LOOKING FOR") || upper.contains("WHO YOU")) return "REQUIREMENTS";
        if (upper.contains("BENEFIT") || upper.contains("PERK") || upper.contains("OFFER") || upper.contains("COMPENSATION")) return "BENEFITS";
        if (upper.contains("ABOUT") || upper.contains("MISSION")) return "ABOUT";
        return upper;
    }

    /**
     * Extracts salary ranges and normalizes 'k' abbreviations into full numbers.
     */
    public SalaryInfo extractSalary(String text) {
        Matcher rangeMatcher = SALARY_RANGE_PATTERN.matcher(text);
        if (rangeMatcher.find()) {
            String currSymbol = rangeMatcher.group(1) != null ? rangeMatcher.group(1) : rangeMatcher.group(3);
            double min = parseNumber(rangeMatcher.group(2));
            double max = parseNumber(rangeMatcher.group(4));
            String period = parsePeriod(rangeMatcher.group(5));
            String currency = normalizeCurrency(currSymbol);

            return new SalaryInfo(min, max, currency, period);
        }

        Matcher singleMatcher = SINGLE_SALARY_PATTERN.matcher(text);
        if (singleMatcher.find()) {
            String currSymbol = singleMatcher.group(1);
            double amount = parseNumber(singleMatcher.group(2));
            String period = parsePeriod(singleMatcher.group(3));
            String currency = normalizeCurrency(currSymbol);

            return new SalaryInfo(amount, amount, currency, period);
        }

        return new SalaryInfo(null, null, "USD", "ANNUAL");
    }

    private double parseNumber(String raw) {
        if (raw == null) return 0.0;
        String clean = raw.trim().toLowerCase().replace(",", "");
        if (clean.endsWith("k")) {
            double base = Double.parseDouble(clean.substring(0, clean.length() - 1));
            return base * 1000.0;
        }
        return Double.parseDouble(clean);
    }

    private String parsePeriod(String raw) {
        if (raw == null) return "ANNUAL";
        String lower = raw.toLowerCase();
        if (lower.contains("hour") || lower.contains("hr")) return "HOURLY";
        if (lower.contains("month") || lower.contains("mo")) return "MONTHLY";
        return "ANNUAL";
    }

    private String normalizeCurrency(String symbol) {
        if (symbol == null) return "USD";
        return switch (symbol.toUpperCase()) {
            case "$", "USD" -> "USD";
            case "€", "EUR" -> "EUR";
            case "£", "GBP" -> "GBP";
            case "₹", "INR" -> "INR";
            default -> "USD";
        };
    }

    /**
     * Extracts minimum required experience years.
     */
    public Integer extractExperienceYears(String rawContent, Map<String, String> sections) {
        String searchTarget = sections.getOrDefault("REQUIREMENTS", rawContent);

        Matcher range = EXP_RANGE_PATTERN.matcher(searchTarget);
        if (range.find()) {
            try {
                return Integer.parseInt(range.group(1));
            } catch (NumberFormatException ignored) {}
        }

        Matcher single = EXP_SINGLE_PATTERN.matcher(searchTarget);
        if (single.find()) {
            try {
                return Integer.parseInt(single.group(1));
            } catch (NumberFormatException ignored) {}
        }

        return 2; // Standard default assumption if unmentioned
    }

    public String extractDegree(String text) {
        Matcher matcher = DEGREE_PATTERN.matcher(text);
        if (matcher.find()) {
            String match = matcher.group(1);
            if (match.toLowerCase().contains("bachelor") || match.equalsIgnoreCase("bs") || match.equalsIgnoreCase("ba")) {
                return "Bachelor's Degree";
            }
            if (match.toLowerCase().contains("master") || match.equalsIgnoreCase("ms") || match.equalsIgnoreCase("mba")) {
                return "Master's Degree";
            }
            if (match.toLowerCase().contains("phd") || match.toLowerCase().contains("doctorate")) {
                return "Ph.D. / Doctorate";
            }
            return match;
        }
        return null;
    }

    public String detectWorkMode(String text) {
        if (REMOTE_PATTERN.matcher(text).find()) return "REMOTE";
        if (HYBRID_PATTERN.matcher(text).find()) return "HYBRID";
        if (ON_SITE_PATTERN.matcher(text).find()) return "ON_SITE";
        return "REMOTE"; // Default
    }

    public JobType detectJobType(String text) {
        if (INTERN_PATTERN.matcher(text).find()) return JobType.INTERNSHIP;
        if (CONTRACT_PATTERN.matcher(text).find()) return JobType.CONTRACT;
        if (PART_TIME_PATTERN.matcher(text).find()) return JobType.PART_TIME;
        return JobType.FULL_TIME;
    }

    private String detectJobTitle(String text, Map<String, String> sections) {
        String[] lines = text.split("\\r?\\n");
        for (int i = 0; i < Math.min(lines.length, 5); i++) {
            String line = lines[i].trim();
            if (line.isBlank() || line.length() < 3 || line.length() > 80) continue;
            if (line.toLowerCase().contains("engineer") || line.toLowerCase().contains("developer") ||
                line.toLowerCase().contains("architect") || line.toLowerCase().contains("manager") ||
                line.toLowerCase().contains("designer") || line.toLowerCase().contains("lead") ||
                line.toLowerCase().contains("specialist") || line.toLowerCase().contains("analyst")) {
                return line;
            }
        }
        return "Target Role";
    }

    private String detectCompanyName(String text, Map<String, String> sections) {
        Pattern pattern = Pattern.compile("(?i)(?:at|about|join)[ \\t]+([A-Z][a-zA-Z0-9&]+(?:[ \\t]+[A-Z][a-zA-Z0-9&]+)?)");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            String candidate = matcher.group(1).trim();
            if (candidate.length() > 1 && !candidate.equalsIgnoreCase("the") && !candidate.equalsIgnoreCase("our")) {
                return candidate;
            }
        }
        return "Target Company";
    }

    private List<String> splitIntoBullets(String sectionText) {
        if (sectionText == null || sectionText.isBlank()) return Collections.emptyList();
        String[] raw = sectionText.split("\\n(?=[•\\-\\*\\d+\\.]|\\s{2,})|\\n\\n+");
        return Arrays.stream(raw)
            .map(String::trim)
            .filter(item -> !item.isBlank() && item.length() > 8)
            .collect(Collectors.toList());
    }

    private String generateCleanSummary(String title, String company, Integer exp, String workMode, SalaryInfo sal) {
        StringBuilder sb = new StringBuilder();
        sb.append(title != null ? title : "Role");
        if (company != null && !company.isBlank()) {
            sb.append(" at ").append(company);
        }
        sb.append(". Work mode: ").append(workMode);
        if (exp != null && exp > 0) {
            sb.append(", requiring ~").append(exp).append("+ years experience");
        }
        if (sal.min != null && sal.max != null) {
            sb.append(String.format(". Estimated Compensation: %s %,.0f - %,.0f (%s)", sal.currency, sal.min, sal.max, sal.period));
        }
        sb.append(".");
        return sb.toString();
    }

    public static class SalaryInfo {
        public final Double min;
        public final Double max;
        public final String currency;
        public final String period;

        public SalaryInfo(Double min, Double max, String currency, String period) {
            this.min = min;
            this.max = max;
            this.currency = currency;
            this.period = period;
        }
    }
}
