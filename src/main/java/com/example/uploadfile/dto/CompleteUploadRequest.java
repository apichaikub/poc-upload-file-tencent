package com.example.uploadfile.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CompleteUploadRequest {

    @NotBlank(message = "objectKey is required")
    private String objectKey;
}
