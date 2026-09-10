package com.example.uploadfile.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.List;

@Data
@ConfigurationProperties(prefix = "app.file")
public class FileUploadProperties {

    private long maxSizeBytes = 104_857_600L; // 100 MB

    private List<String> allowedContentTypes = Arrays.asList(
            "image/png",
            "image/jpeg",
            "image/gif",
            "application/pdf",
            "application/zip",
            "text/plain",
            "video/mp4"
    );
}
