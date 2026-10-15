package com.shashank.jobautomation.dto.response;

import com.shashank.jobautomation.constant.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationResponse {

    private Long id;
    private String companyName;
    private String jobTitle;
    private String jobUrl;
    private String location;
    private String salary;
    private ApplicationStatus status;
    private LocalDate appliedDate;
    private LocalDate lastContactDate;
    private String contactPersonName;
    private String contactEmail;
    private String notes;

    // Connected Entities
    private Long jobDescriptionId;
    private Long resumeId;
    private String resumeTitle;
    private Double atsScore;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
