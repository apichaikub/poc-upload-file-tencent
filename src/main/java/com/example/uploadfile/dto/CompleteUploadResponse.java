package com.example.uploadfile.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompleteUploadResponse {

    private Long id;

    private String objectKey;

    private String fileName;

    private String status;

    private long fileSize;

    private Instant uploadedAt;
}
