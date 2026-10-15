package com.shashank.jobautomation.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParseTextRequest {

    @NotBlank(message = "Resume text content cannot be blank")
    private String text;
}
