package com.shashank.jobautomation.dto.response;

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
public class ResumeResponse {

    private Long id;
    private String title;
    private String fileName;
    private String filePath;
    private String fileType;
    private Long fileSize;
    private String summary;
    private Double yearsOfExperience;
    private boolean isPrimary;

    @Builder.Default
    private Set<String> skills = new HashSet<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
