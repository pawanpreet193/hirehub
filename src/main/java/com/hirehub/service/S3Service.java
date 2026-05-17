package com.hirehub.service;

import org.springframework.web.multipart.MultipartFile;

public interface S3Service {
    String uploadFile(MultipartFile file, String keyPrefix);
    String uploadBytes(byte[] bytes, String key, String contentType);
    String generatePresignedUrl(String s3Key);
}
