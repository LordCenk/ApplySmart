package com.shashank.jobautomation.service.parser;

import com.shashank.jobautomation.dto.response.DocumentParseResult;
import com.shashank.jobautomation.dto.response.ParsedResumeResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeParserService {

    private final DocumentParserService documentParserService;
    private final ResumeStructureParser structureParser;

    /**
     * Parses an uploaded resume MultipartFile into a structured response.
     */
    public ParsedResumeResponse parseResume(MultipartFile file) throws IOException {
        log.info("Starting resume extraction for uploaded file: {}", file.getOriginalFilename());
        DocumentParseResult rawResult = documentParserService.parseDocument(file);
        ParsedResumeResponse structured = structureParser.extractStructure(rawResult);
        log.info("Resume extraction complete for '{}'. Identified {} skills, candidate: '{}'",
            file.getOriginalFilename(), structured.getSkills().size(), structured.getCandidateName());
        return structured;
    }

    /**
     * Parses a local resume File into a structured response.
     */
    public ParsedResumeResponse parseResume(File file) throws IOException {
        log.info("Starting resume extraction for local file: {}", file.getAbsolutePath());
        DocumentParseResult rawResult = documentParserService.parseDocument(file);
        return structureParser.extractStructure(rawResult);
    }

    /**
     * Directly parses raw text (e.g. pasted resume text).
     */
    public ParsedResumeResponse parseResumeText(String rawText) {
        DocumentParseResult rawResult = DocumentParseResult.builder()
            .text(rawText)
            .contentType("text/plain")
            .pageCount(1)
            .parserUsed("DIRECT_TEXT")
            .ocrApplied(false)
            .build();
        return structureParser.extractStructure(rawResult);
    }
}
