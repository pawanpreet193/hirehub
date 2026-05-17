package com.hirehub.service;

import com.hirehub.domain.entity.Application;
import com.hirehub.domain.entity.Document;
import com.hirehub.domain.entity.User;
import com.hirehub.domain.enums.DocumentType;
import org.springframework.web.multipart.MultipartFile;

public interface DocumentService {
    Document store(User user, Application application, MultipartFile file, DocumentType type);
}
