package com.shashank.jobautomation.dto.response;

import com.shashank.jobautomation.constant.JobType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {

    private Long id;
    private String jobTitle;
    private String companyName;
    private String location;
    private JobType jobType;
    private String jobUrl;
    private String rawContent;
    private String parsedRequirements;
    private Double minSalary;
    private Double maxSalary;
    private String currency;
    private Integer experienceRequiredYears;

    @Builder.Default
    private Set<String> requiredSkills = new HashSet<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
