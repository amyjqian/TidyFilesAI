package com.smartsort.service;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Service
public class FileWatcherService {

    private static final Logger logger = LoggerFactory.getLogger(FileWatcherService.class);

    @Value("${tidyfiles.source-directory}")
    private String sourceDirectoryPath;

    @Value("${tidyfiles.file-processing-delay:5000}")
    private long processingDelay;

    private final FileOrganizerService fileOrganizerService;
    private WatchService watchService;
    private ExecutorService executorService;
    private boolean running;

    public FileWatcherService(FileOrganizerService fileOrganizerService) {
        this.fileOrganizerService = fileOrganizerService;
    }

    @PostConstruct
    public void startWatching() {
        try {
            Path path = Paths.get(sourceDirectoryPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            this.watchService = FileSystems.getDefault().newWatchService();
            path.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);

            this.running = true;
            this.executorService = Executors.newSingleThreadExecutor();
            this.executorService.submit(this::processEvents);
            logger.info("Started watching directory: {}", sourceDirectoryPath);
        } catch (IOException e) {
            logger.error("Failed to start file watcher", e);
        }
    }

    private void processEvents() {
        while (running) {
            try {
                WatchKey key = watchService.take();
                for (WatchEvent<?> event : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = event.kind();

                    if (kind == StandardWatchEventKinds.OVERFLOW) {
                        continue;
                    }

                    @SuppressWarnings("unchecked")
                    WatchEvent<Path> ev = (WatchEvent<Path>) event;
                    Path filename = ev.context();
                    Path child = Paths.get(sourceDirectoryPath).resolve(filename);

                    // Ignore hidden files and temporary files
                    if (!Files.isHidden(child) && !filename.toString().startsWith(".")) {
                        // Give the file a moment to be fully written (simple approach)
                        // In production, might need more robust checking or retries
                        // Give the file a moment to be fully written (simple approach)
                        // In production, might need more robust checking or retries
                        Thread.sleep(processingDelay);
                        fileOrganizerService.processFile(child.toFile());
                    }
                }
                boolean valid = key.reset();
                if (!valid) {
                    break;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("File watcher interrupted");
            } catch (Exception e) {
                logger.error("Error processing file event", e);
            }
        }
    }

    @PreDestroy
    public void stopWatching() {
        this.running = false;
        if (executorService != null) {
            executorService.shutdownNow();
        }
        if (watchService != null) {
            try {
                watchService.close();
            } catch (IOException e) {
                logger.error("Error closing watch service", e);
            }
        }
    }
}
