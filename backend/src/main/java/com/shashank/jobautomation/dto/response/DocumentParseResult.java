package com.shashank.jobautomation.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentParseResult {

    private String text;
    private String contentType;
    private Integer pageCount;
    private String parserUsed;
    private boolean ocrApplied;
}
