package com.example.uploadfile.service;

import com.example.uploadfile.config.CosProperties;
import com.example.uploadfile.config.FileUploadProperties;
import com.example.uploadfile.dto.CompleteUploadRequest;
import com.example.uploadfile.dto.CompleteUploadResponse;
import com.example.uploadfile.dto.UploadUrlRequest;
import com.example.uploadfile.dto.UploadUrlResponse;
import com.example.uploadfile.entity.FileMetadata;
import com.example.uploadfile.exception.InvalidFileException;
import com.example.uploadfile.repository.FileMetadataRepository;
import com.qcloud.cos.model.ObjectMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileUploadService {

    private static final DateTimeFormatter DATE_PREFIX = DateTimeFormatter.ofPattern("yyyy/MM/dd")
            .withZone(ZoneOffset.UTC);

    private final CosService cosService;
    private final FileMetadataRepository fileMetadataRepository;
    private final FileUploadProperties fileUploadProperties;
    private final CosProperties cosProperties;

    public UploadUrlResponse createUploadUrl(UploadUrlRequest request) {
        validate(request);

        String objectKey = generateObjectKey(request.getFileName());
        URL presignedUrl = cosService.generatePresignedPutUrl(objectKey, request.getContentType());

        Instant expiresAt = Instant.now().plusSeconds(cosProperties.getUploadUrlExpirationMinutes() * 60);

        return new UploadUrlResponse(presignedUrl.toString(), objectKey, "PUT", expiresAt);
    }

    public CompleteUploadResponse completeUpload(CompleteUploadRequest request) {
        ObjectMetadata cosMetadata = cosService.verifyObjectExists(request.getObjectKey());

        FileMetadata metadata = fileMetadataRepository.findByObjectKey(request.getObjectKey())
                .orElseGet(FileMetadata::new);
        metadata.setObjectKey(request.getObjectKey());
        metadata.setFileName(extractFileName(request.getObjectKey()));
        metadata.setContentType(cosMetadata.getContentType());
        metadata.setFileSize(cosMetadata.getContentLength());
        metadata.setStatus("COMPLETED");
        if (metadata.getCreatedAt() == null) {
            metadata.setCreatedAt(Instant.now());
        }
        metadata.setUploadedAt(Instant.now());

        FileMetadata saved = fileMetadataRepository.save(metadata);

        return new CompleteUploadResponse(
                saved.getId(),
                saved.getObjectKey(),
                saved.getFileName(),
                saved.getStatus(),
                saved.getFileSize(),
                saved.getUploadedAt()
        );
    }

    private void validate(UploadUrlRequest request) {
        if (request.getFileSize() > fileUploadProperties.getMaxSizeBytes()) {
            throw new InvalidFileException(String.format(
                    "fileSize %d exceeds max allowed size of %d bytes",
                    request.getFileSize(), fileUploadProperties.getMaxSizeBytes()));
        }
        if (!fileUploadProperties.getAllowedContentTypes().contains(request.getContentType())) {
            throw new InvalidFileException("contentType not allowed: " + request.getContentType());
        }
    }

    private String generateObjectKey(String fileName) {
        String datePrefix = DATE_PREFIX.format(Instant.now());
        String sanitized = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        return datePrefix + "/" + UUID.randomUUID() + "-" + sanitized;
    }

    private String extractFileName(String objectKey) {
        int idx = objectKey.lastIndexOf('/');
        return idx >= 0 ? objectKey.substring(idx + 1) : objectKey;
    }
}
