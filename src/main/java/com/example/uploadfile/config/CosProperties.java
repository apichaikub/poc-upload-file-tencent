package com.example.uploadfile.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "tencent.cos")
public class CosProperties {

    /**
     * SecretId from Tencent Cloud CAM. Provided via env var, never committed.
     */
    private String secretId;

    /**
     * SecretKey from Tencent Cloud CAM. Provided via env var, never committed.
     */
    private String secretKey;

    private String region = "ap-guangzhou";

    private String bucketName;

    private long uploadUrlExpirationMinutes = 15;
}
