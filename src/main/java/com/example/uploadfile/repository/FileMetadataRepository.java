package com.example.uploadfile.repository;

import com.example.uploadfile.entity.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FileMetadataRepository extends JpaRepository<FileMetadata, Long> {

    Optional<FileMetadata> findByObjectKey(String objectKey);
}
