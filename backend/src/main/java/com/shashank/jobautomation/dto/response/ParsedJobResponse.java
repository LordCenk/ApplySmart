package com.shashank.jobautomation.dto.response;

import com.shashank.jobautomation.constant.JobType;

import java.util.*;

public class ParsedJobResponse {

    private String detectedJobTitle;
    private String detectedCompany;
    private String location;
    private String workMode;
    private JobType jobType;

    private Double minSalary;
    private Double maxSalary;
    private String currency;
    private String salaryPeriod;

    private Integer experienceRequiredYears;
    private String requiredDegree;

    private Set<String> requiredSkills = new LinkedHashSet<>();
    private Set<String> preferredSkills = new LinkedHashSet<>();
    private Set<String> allSkills = new LinkedHashSet<>();

    private List<String> responsibilities = new ArrayList<>();
    private List<String> qualifications = new ArrayList<>();
    private List<String> benefits = new ArrayList<>();

    private Map<String, String> sections = new LinkedHashMap<>();
    private String cleanSummary;

    public ParsedJobResponse() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final ParsedJobResponse target = new ParsedJobResponse();

        public Builder detectedJobTitle(String detectedJobTitle) {
            target.detectedJobTitle = detectedJobTitle;
            return this;
        }

        public Builder detectedCompany(String detectedCompany) {
            target.detectedCompany = detectedCompany;
            return this;
        }

        public Builder location(String location) {
            target.location = location;
            return this;
        }

        public Builder workMode(String workMode) {
            target.workMode = workMode;
            return this;
        }

        public Builder jobType(JobType jobType) {
            target.jobType = jobType;
            return this;
        }

        public Builder minSalary(Double minSalary) {
            target.minSalary = minSalary;
            return this;
        }

        public Builder maxSalary(Double maxSalary) {
            target.maxSalary = maxSalary;
            return this;
        }

        public Builder currency(String currency) {
            target.currency = currency;
            return this;
        }

        public Builder salaryPeriod(String salaryPeriod) {
            target.salaryPeriod = salaryPeriod;
            return this;
        }

        public Builder experienceRequiredYears(Integer experienceRequiredYears) {
            target.experienceRequiredYears = experienceRequiredYears;
            return this;
        }

        public Builder requiredDegree(String requiredDegree) {
            target.requiredDegree = requiredDegree;
            return this;
        }

        public Builder requiredSkills(Set<String> requiredSkills) {
            target.requiredSkills = requiredSkills != null ? requiredSkills : new LinkedHashSet<>();
            return this;
        }

        public Builder preferredSkills(Set<String> preferredSkills) {
            target.preferredSkills = preferredSkills != null ? preferredSkills : new LinkedHashSet<>();
            return this;
        }

        public Builder allSkills(Set<String> allSkills) {
            target.allSkills = allSkills != null ? allSkills : new LinkedHashSet<>();
            return this;
        }

        public Builder responsibilities(List<String> responsibilities) {
            target.responsibilities = responsibilities != null ? responsibilities : new ArrayList<>();
            return this;
        }

        public Builder qualifications(List<String> qualifications) {
            target.qualifications = qualifications != null ? qualifications : new ArrayList<>();
            return this;
        }

        public Builder benefits(List<String> benefits) {
            target.benefits = benefits != null ? benefits : new ArrayList<>();
            return this;
        }

        public Builder sections(Map<String, String> sections) {
            target.sections = sections != null ? sections : new LinkedHashMap<>();
            return this;
        }

        public Builder cleanSummary(String cleanSummary) {
            target.cleanSummary = cleanSummary;
            return this;
        }

        public ParsedJobResponse build() {
            return target;
        }
    }

    // Getters and Setters
    public String getDetectedJobTitle() { return detectedJobTitle; }
    public void setDetectedJobTitle(String detectedJobTitle) { this.detectedJobTitle = detectedJobTitle; }

    public String getDetectedCompany() { return detectedCompany; }
    public void setDetectedCompany(String detectedCompany) { this.detectedCompany = detectedCompany; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getWorkMode() { return workMode; }
    public void setWorkMode(String workMode) { this.workMode = workMode; }

    public JobType getJobType() { return jobType; }
    public void setJobType(JobType jobType) { this.jobType = jobType; }

    public Double getMinSalary() { return minSalary; }
    public void setMinSalary(Double minSalary) { this.minSalary = minSalary; }

    public Double getMaxSalary() { return maxSalary; }
    public void setMaxSalary(Double maxSalary) { this.maxSalary = maxSalary; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getSalaryPeriod() { return salaryPeriod; }
    public void setSalaryPeriod(String salaryPeriod) { this.salaryPeriod = salaryPeriod; }

    public Integer getExperienceRequiredYears() { return experienceRequiredYears; }
    public void setExperienceRequiredYears(Integer experienceRequiredYears) { this.experienceRequiredYears = experienceRequiredYears; }

    public String getRequiredDegree() { return requiredDegree; }
    public void setRequiredDegree(String requiredDegree) { this.requiredDegree = requiredDegree; }

    public Set<String> getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(Set<String> requiredSkills) { this.requiredSkills = requiredSkills; }

    public Set<String> getPreferredSkills() { return preferredSkills; }
    public void setPreferredSkills(Set<String> preferredSkills) { this.preferredSkills = preferredSkills; }

    public Set<String> getAllSkills() { return allSkills; }
    public void setAllSkills(Set<String> allSkills) { this.allSkills = allSkills; }

    public List<String> getResponsibilities() { return responsibilities; }
    public void setResponsibilities(List<String> responsibilities) { this.responsibilities = responsibilities; }

    public List<String> getQualifications() { return qualifications; }
    public void setQualifications(List<String> qualifications) { this.qualifications = qualifications; }

    public List<String> getBenefits() { return benefits; }
    public void setBenefits(List<String> benefits) { this.benefits = benefits; }

    public Map<String, String> getSections() { return sections; }
    public void setSections(Map<String, String> sections) { this.sections = sections; }

    public String getCleanSummary() { return cleanSummary; }
    public void setCleanSummary(String cleanSummary) { this.cleanSummary = cleanSummary; }
}
