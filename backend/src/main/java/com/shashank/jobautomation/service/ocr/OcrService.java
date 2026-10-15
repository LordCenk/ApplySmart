package com.shashank.jobautomation.service.ocr;

import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

@Slf4j
@Service
public class OcrService {

    @Value("${app.ocr.tessdata-path:}")
    private String tessdataPath;

    @Value("${app.ocr.language:eng}")
    private String language;

    private ITesseract createTesseractInstance() {
        ITesseract tesseract = new Tesseract();
        if (tessdataPath != null && !tessdataPath.isBlank()) {
            File tessFolder = new File(tessdataPath);
            if (tessFolder.exists()) {
                tesseract.setDatapath(tessdataPath);
            }
        }
        tesseract.setLanguage(language);
        return tesseract;
    }

    /**
     * Check if Tesseract OCR engine is functional on this system.
     */
    public boolean isOcrAvailable() {
        try {
            ITesseract tesseract = createTesseractInstance();
            // Test with a tiny 1x1 blank image to verify native library loading
            BufferedImage testImg = new BufferedImage(10, 10, BufferedImage.TYPE_BYTE_GRAY);
            tesseract.doOCR(testImg);
            return true;
        } catch (Throwable t) {
            log.warn("Tesseract OCR is not active on this environment: {}. Scanned image OCR will be bypassed.", t.getMessage());
            return false;
        }
    }

    /**
     * Extract text from an image file (PNG, JPG, TIFF, etc.).
     */
    public String extractTextFromImage(File imageFile) {
        if (!isOcrAvailable()) {
            log.warn("OCR is unavailable. Skipping OCR on image: {}", imageFile.getName());
            return "";
        }
        try {
            ITesseract tesseract = createTesseractInstance();
            return tesseract.doOCR(imageFile);
        } catch (TesseractException e) {
            log.error("Failed to perform OCR on image file: {}", imageFile.getAbsolutePath(), e);
            return "";
        }
    }

    /**
     * Extract text from a BufferedImage.
     */
    public String extractTextFromImage(BufferedImage bufferedImage) {
        if (!isOcrAvailable()) {
            return "";
        }
        try {
            ITesseract tesseract = createTesseractInstance();
            return tesseract.doOCR(bufferedImage);
        } catch (TesseractException e) {
            log.error("Failed to perform OCR on buffered image", e);
            return "";
        }
    }

    /**
     * Extract text from a scanned PDF by rendering each page to a high-DPI image and running OCR.
     */
    public String extractTextFromScannedPdf(byte[] pdfBytes) {
        if (!isOcrAvailable()) {
            log.warn("OCR is unavailable. Cannot run OCR on scanned PDF.");
            return "";
        }

        StringBuilder fullText = new StringBuilder();
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            PDFRenderer renderer = new PDFRenderer(document);
            int pageCount = document.getNumberOfPages();
            log.info("Running OCR across {} pages of scanned PDF...", pageCount);

            ITesseract tesseract = createTesseractInstance();
            for (int page = 0; page < pageCount; page++) {
                // Render at 300 DPI for high-accuracy OCR recognition
                BufferedImage pageImage = renderer.renderImageWithDPI(page, 300, ImageType.RGB);
                String pageText = tesseract.doOCR(pageImage);
                if (pageText != null && !pageText.isBlank()) {
                    fullText.append(pageText).append("\n");
                }
            }
        } catch (IOException | TesseractException e) {
            log.error("Error occurred while executing OCR on scanned PDF", e);
        }

        return fullText.toString().trim();
    }
}
