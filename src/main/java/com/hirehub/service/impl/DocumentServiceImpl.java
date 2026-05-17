package com.hirehub.service.impl;

import com.hirehub.domain.entity.Application;
import com.hirehub.domain.entity.Document;
import com.hirehub.domain.entity.User;
import com.hirehub.domain.enums.DocumentType;
import com.hirehub.repository.DocumentRepository;
import com.hirehub.service.DocumentService;
import com.hirehub.service.S3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final S3Service s3Service;

    @Value("${app.uploads.max-resume-size-bytes}")
    private long maxResumeSize;

    @Override
    public Document store(User user, Application application, MultipartFile file, DocumentType type) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }
        if (type == DocumentType.RESUME && file.getSize() > maxResumeSize) {
            throw new IllegalArgumentException("Resume must be 5MB or smaller");
        }
        String contentType = file.getContentType();
        if (type == DocumentType.RESUME && !("application/pdf".equals(contentType) || "application/vnd.openxmlformats-officedocument.wordprocessingml.document".equals(contentType))) {
            throw new IllegalArgumentException("Resume must be PDF or DOCX");
        }
        String key = s3Service.uploadFile(file, "documents/" + user.getId());
        return documentRepository.save(Document.builder()
                .user(user)
                .application(application)
                .documentType(type)
                .fileName(file.getOriginalFilename())
                .s3Key(key)
                .s3Url(s3Service.generatePresignedUrl(key))
                .fileSizeBytes(file.getSize())
                .mimeType(contentType)
                .build());
    }
}
