package com.shashank.jobautomation.service.parser;

import com.shashank.jobautomation.dto.response.DocumentParseResult;
import com.shashank.jobautomation.service.ocr.OcrService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentParserService {

    private final OcrService ocrService;
    private final Tika tika = new Tika();

    /**
     * Parse raw document text and metadata from a MultipartFile.
     */
    public DocumentParseResult parseDocument(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        byte[] bytes = file.getBytes();
        String detectedContentType = tika.detect(bytes, filename);
        return parseBytes(bytes, filename, detectedContentType);
    }

    /**
     * Parse raw document text and metadata from a local File.
     */
    public DocumentParseResult parseDocument(File file) throws IOException {
        byte[] bytes = Files.readAllBytes(file.toPath());
        String filename = file.getName().toLowerCase();
        String detectedContentType = tika.detect(file);
        return parseBytes(bytes, filename, detectedContentType);
    }

    /**
     * Core router for document extraction based on extension and MIME type.
     */
    public DocumentParseResult parseBytes(byte[] bytes, String filename, String contentType) throws IOException {
        if (contentType == null || contentType.isBlank()) {
            contentType = tika.detect(bytes, filename);
        }

        log.debug("Parsing document: filename='{}', detected contentType='{}'", filename, contentType);

        // 1. PDF Handling
        if (contentType.equalsIgnoreCase("application/pdf") || filename.endsWith(".pdf")) {
            return parsePdf(bytes);
        }

        // 2. Modern Word Document (.docx)
        if (filename.endsWith(".docx") || contentType.contains("wordprocessingml")) {
            return parseDocx(bytes, contentType);
        }

        // 3. Image Files (PNG, JPG, TIFF) -> OCR
        if (contentType.startsWith("image/") || filename.endsWith(".png") || filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
            return parseImageWithOcr(bytes, contentType);
        }

        // 4. Fallback for all other formats (.doc, .rtf, .txt, .html, .odt) via Apache Tika
        return parseWithTika(bytes, contentType);
    }

    /**
     * Parses PDF using Apache PDFBox.
     * If the document has no extractable text (e.g. scanned image resume), triggers OCR fallback.
     */
    private DocumentParseResult parsePdf(byte[] pdfBytes) throws IOException {
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            int pageCount = document.getNumberOfPages();
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document).trim();

            // If text is empty or virtually empty (< 40 characters for a whole page), it's likely scanned
            if (text.length() < 40 && ocrService.isOcrAvailable()) {
                log.info("PDF contains virtually no embedded text (length={}). Attempting OCR fallback...", text.length());
                String ocrText = ocrService.extractTextFromScannedPdf(pdfBytes);
                if (!ocrText.isBlank()) {
                    return DocumentParseResult.builder()
                        .text(ocrText)
                        .contentType("application/pdf")
                        .pageCount(pageCount)
                        .parserUsed("PDFBOX_WITH_TESSERACT_OCR")
                        .ocrApplied(true)
                        .build();
                }
            }

            return DocumentParseResult.builder()
                .text(text)
                .contentType("application/pdf")
                .pageCount(pageCount)
                .parserUsed("PDFBOX")
                .ocrApplied(false)
                .build();
        }
    }

    /**
     * Parses DOCX files using Apache POI XWPF.
     */
    private DocumentParseResult parseDocx(byte[] bytes, String contentType) {
        try (InputStream is = new ByteArrayInputStream(bytes);
             XWPFDocument doc = new XWPFDocument(is);
             XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {

            String text = extractor.getText().trim();
            return DocumentParseResult.builder()
                .text(text)
                .contentType(contentType)
                .pageCount(1) // POI does not calculate pagination
                .parserUsed("APACHE_POI_XWPF")
                .ocrApplied(false)
                .build();
        } catch (Exception e) {
            log.warn("Apache POI failed on docx, falling back to Tika parser: {}", e.getMessage());
            return parseWithTika(bytes, contentType);
        }
    }

    /**
     * Parses image resumes using Tesseract OCR.
     */
    private DocumentParseResult parseImageWithOcr(byte[] bytes, String contentType) throws IOException {
        Path tempFile = Files.createTempFile("ocr_upload_", ".tmp");
        try {
            Files.write(tempFile, bytes);
            String text = ocrService.extractTextFromImage(tempFile.toFile());
            return DocumentParseResult.builder()
                .text(text)
                .contentType(contentType)
                .pageCount(1)
                .parserUsed("TESSERACT_OCR")
                .ocrApplied(true)
                .build();
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    /**
     * Universal fallback extraction using Apache Tika.
     */
    private DocumentParseResult parseWithTika(byte[] bytes, String contentType) {
        try (InputStream is = new ByteArrayInputStream(bytes)) {
            String text = tika.parseToString(is).trim();
            return DocumentParseResult.builder()
                .text(text)
                .contentType(contentType)
                .pageCount(1)
                .parserUsed("APACHE_TIKA")
                .ocrApplied(false)
                .build();
        } catch (Exception e) {
            log.error("Apache Tika failed to parse document: {}", e.getMessage(), e);
            return DocumentParseResult.builder()
                .text("")
                .contentType(contentType)
                .pageCount(0)
                .parserUsed("FAILED")
                .ocrApplied(false)
                .build();
        }
    }
}
