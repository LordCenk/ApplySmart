package com.shashank.jobautomation.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchRequest {

    private Long resumeId;
    private Long jobDescriptionId;

    // Optional direct text input for on-the-fly comparison without pre-saving to DB
    private String resumeText;
    private String jobDescriptionText;
}
