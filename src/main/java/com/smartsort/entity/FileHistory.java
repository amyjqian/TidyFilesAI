package com.smartsort.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class FileHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String originalFilename;
    private String category;
    private String destinationPath;
    private LocalDateTime processedAt;
    private String status; // SUCCESS, FAILED

    public FileHistory() {
        this.processedAt = LocalDateTime.now();
    }

    public FileHistory(String originalFilename, String category, String destinationPath, String status) {
        this();
        this.originalFilename = originalFilename;
        this.category = category;
        this.destinationPath = destinationPath;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public String getCategory() {
        return category;
    }

    public String getDestinationPath() {
        return destinationPath;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public String getStatus() {
        return status;
    }
}
