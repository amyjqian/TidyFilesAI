package com.smartsort.service;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

@Service
public class ContentExtractorService {

    private static final Logger logger = LoggerFactory.getLogger(ContentExtractorService.class);
    private final Tika tika;

    public ContentExtractorService() {
        this.tika = new Tika();
        // Set max string length if needed, default is usually sufficient but for LLMs
        // we might want to truncate
        this.tika.setMaxStringLength(100 * 1024); // 100KB limit to avoid token exhaustion
    }

    public String extractContent(File file) {
        try {
            logger.info("Extracting content from file: {}", file.getName());
            return tika.parseToString(file);
        } catch (IOException | TikaException e) {
            logger.error("Failed to extract content from file: {}", file.getName(), e);
            return "Error extracting content: " + e.getMessage();
        }
    }
}
