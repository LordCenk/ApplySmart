package com.shashank.jobautomation.dto.request;

import com.shashank.jobautomation.constant.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationRequest {

    private Long jobDescriptionId;
    private Long resumeId;

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    private String jobUrl;
    private String location;
    private String salary;

    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.SAVED;

    private LocalDate appliedDate;
    private String contactPersonName;
    private String contactEmail;
    private String notes;
}
