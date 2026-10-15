package com.shashank.jobautomation.dto.request;

import com.shashank.jobautomation.constant.JobType;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobRequest {

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    @NotBlank(message = "Company name is required")
    private String companyName;

    private String location;

    @Builder.Default
    private JobType jobType = JobType.FULL_TIME;

    private String jobUrl;

    @NotBlank(message = "Job description content is required")
    private String rawContent;

    private Double minSalary;
    private Double maxSalary;

    @Builder.Default
    private String currency = "USD";

    private Integer experienceRequiredYears;

    @Builder.Default
    private Set<String> skills = new HashSet<>();
}
