package com.example.uploadfile;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class UploadFileTencentApplication {

    public static void main(String[] args) {
        SpringApplication.run(UploadFileTencentApplication.class, args);
    }
}
