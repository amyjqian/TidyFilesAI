package com.smartsort.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.smartsort.entity.FileHistory;
import com.smartsort.repository.FileHistoryRepository;

@Service
public class FileOrganizerService {

    private static final Logger logger = LoggerFactory.getLogger(FileOrganizerService.class);

    @Value("${tidyfiles.target-directory-base}")
    private String targetDirectoryBase;

    private final ContentExtractorService contentExtractorService;
    private final ClassifierService classifierService;
    private final FileHistoryRepository fileHistoryRepository;

    public FileOrganizerService(ContentExtractorService contentExtractorService,
            ClassifierService classifierService,
            FileHistoryRepository fileHistoryRepository) {
        this.contentExtractorService = contentExtractorService;
        this.classifierService = classifierService;
        this.fileHistoryRepository = fileHistoryRepository;
    }

    @Value("${tidyfiles.source-directory}")
    private String sourceDirectoryPath;

    public void processExistingFiles() {
        logger.info("Scanning for existing files in: {}", sourceDirectoryPath);
        File sourceDir = new File(sourceDirectoryPath);

        if (sourceDir.exists() && sourceDir.isDirectory()) {
            File[] files = sourceDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile() && !file.isHidden() && !file.getName().startsWith(".")) {
                        processFile(file);
                    }
                }
            }
        } else {
            logger.warn("Source directory does not exist: {}", sourceDirectoryPath);
        }
    }

    public void processFile(File file) {
        logger.info("Processing file: {}", file.getName());

        if (file.isDirectory()) {
            logger.info("Skipping directory: {}", file.getName());
            return;
        }

        try {
            // 1. Extract Content
            String content = contentExtractorService.extractContent(file);

            // 2. Classify
            String category = classifierService.classifyContent(file.getName(), content);

            // 3. Move File
            moveFile(file, category);

        } catch (Exception e) {
            logger.error("Error processing file: {}", file.getName(), e);
            saveHistory(file.getName(), "Unknown", "Failed: " + e.getMessage(), "FAILED");
        }
    }

    private void moveFile(File file, String category) {
        try {
            Path targetDir = Paths.get(targetDirectoryBase, category);
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }

            Path targetPath = targetDir.resolve(file.getName());

            // Handle duplicate files by renaming
            if (Files.exists(targetPath)) {
                String name = file.getName();
                String baseName = name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;
                String extension = name.contains(".") ? name.substring(name.lastIndexOf('.')) : "";
                targetPath = targetDir.resolve(baseName + "_" + System.currentTimeMillis() + extension);
            }

            Files.move(file.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            logger.info("Moved file {} to {}", file.getName(), targetPath);

            saveHistory(file.getName(), category, targetPath.toString(), "SUCCESS");

        } catch (IOException e) {
            logger.error("Failed to move file: {}", file.getName(), e);
            saveHistory(file.getName(), category, "Failed move", "FAILED");
        }
    }

    private void saveHistory(String filename, String category, String path, String status) {
        try {
            FileHistory history = new FileHistory(filename, category, path, status);
            fileHistoryRepository.save(history);
        } catch (Exception e) {
            logger.error("Failed to save history", e);
        }
    }
}
