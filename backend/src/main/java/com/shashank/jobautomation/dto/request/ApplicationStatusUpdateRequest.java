package com.shashank.jobautomation.dto.request;

import com.shashank.jobautomation.constant.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationStatusUpdateRequest {

    @NotNull(message = "New application status is required")
    private ApplicationStatus status;

    private String notes;
}
