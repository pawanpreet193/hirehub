package com.hirehub.service.impl;

import com.hirehub.service.S3Service;
import java.io.IOException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
@RequiredArgsConstructor
public class S3ServiceImpl implements S3Service {

    private final S3Client s3Client;

    @Value("${app.aws.s3-bucket}")
    private String bucket;

    @Override
    public String uploadFile(MultipartFile file, String keyPrefix) {
        String cleanName = file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename().replaceAll("[\\\\/]", "_");
        String key = keyPrefix + "/" + UUID.randomUUID() + "_" + cleanName;
        try {
            s3Client.putObject(PutObjectRequest.builder()
                            .bucket(bucket)
                            .key(key)
                            .contentType(file.getContentType())
                            .build(),
                    RequestBody.fromBytes(file.getBytes()));
            return key;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to read uploaded file", ex);
        }
    }

    @Override
    public String uploadBytes(byte[] bytes, String key, String contentType) {
        s3Client.putObject(PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(key)
                        .contentType(contentType)
                        .build(),
                RequestBody.fromBytes(bytes));
        return key;
    }

    @Override
    public String generatePresignedUrl(String s3Key) {
        return "s3://" + bucket + "/" + s3Key;
    }
}
