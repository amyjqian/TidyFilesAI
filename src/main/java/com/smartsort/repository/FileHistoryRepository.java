package com.smartsort.repository;

import com.smartsort.entity.FileHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileHistoryRepository extends JpaRepository<FileHistory, Long> {
    List<FileHistory> findTop10ByOrderByProcessedAtDesc();
}
