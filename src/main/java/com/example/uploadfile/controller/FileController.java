package com.example.uploadfile.controller;

import com.example.uploadfile.dto.CompleteUploadRequest;
import com.example.uploadfile.dto.CompleteUploadResponse;
import com.example.uploadfile.dto.UploadUrlRequest;
import com.example.uploadfile.dto.UploadUrlResponse;
import com.example.uploadfile.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileUploadService fileUploadService;

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }

    @PostMapping("/upload-url")
    public ResponseEntity<UploadUrlResponse> createUploadUrl(@Valid @RequestBody UploadUrlRequest request) {
        return ResponseEntity.ok(fileUploadService.createUploadUrl(request));
    }

    @PostMapping("/complete")
    public ResponseEntity<CompleteUploadResponse> completeUpload(@Valid @RequestBody CompleteUploadRequest request) {
        return ResponseEntity.ok(fileUploadService.completeUpload(request));
    }
}
