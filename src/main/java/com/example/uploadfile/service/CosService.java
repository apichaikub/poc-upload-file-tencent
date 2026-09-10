package com.example.uploadfile.service;

import com.example.uploadfile.config.CosProperties;
import com.example.uploadfile.exception.ObjectNotFoundException;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.exception.CosServiceException;
import com.qcloud.cos.http.HttpMethodName;
import com.qcloud.cos.model.GeneratePresignedUrlRequest;
import com.qcloud.cos.model.ObjectMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class CosService {

    private final COSClient cosClient;
    private final CosProperties cosProperties;

    public URL generatePresignedPutUrl(String objectKey, String contentType) {
        Date expiration = new Date(System.currentTimeMillis()
                + cosProperties.getUploadUrlExpirationMinutes() * 60 * 1000);

        GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(
                cosProperties.getBucketName(), objectKey, HttpMethodName.PUT);
        request.setExpiration(expiration);
        request.setContentType(contentType);

        return cosClient.generatePresignedUrl(request);
    }

    public ObjectMetadata verifyObjectExists(String objectKey) {
        try {
            return cosClient.getObjectMetadata(cosProperties.getBucketName(), objectKey);
        } catch (CosServiceException ex) {
            if (ex.getStatusCode() == 404) {
                throw new ObjectNotFoundException(
                        "Object not found in COS, upload may not have completed: " + objectKey);
            }
            throw ex;
        }
    }
}
