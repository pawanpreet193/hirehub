package com.hirehub.repository;

import com.hirehub.domain.entity.Document;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, UUID> {
    List<Document> findByUserIdOrderByUploadedAtDesc(UUID userId);
    List<Document> findByApplicationIdOrderByUploadedAtDesc(UUID applicationId);
}
