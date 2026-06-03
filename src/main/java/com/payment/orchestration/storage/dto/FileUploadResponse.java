package com.payment.orchestration.storage.dto;

import com.payment.orchestration.storage.entity.StoredFile;
import com.payment.orchestration.storage.enums.FileReferenceType;
import com.payment.orchestration.storage.enums.StorageProvider;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class FileUploadResponse {

    private UUID             id;
    private String           fileName;
    private String           contentType;
    private Long             fileSize;
    private StorageProvider  storageProvider;
    private String           checksum;
    private UUID             referenceId;
    private FileReferenceType referenceType;
    private LocalDateTime    createdAt;

    public static FileUploadResponse from(StoredFile f) {
        return FileUploadResponse.builder()
                .id(f.getId())
                .fileName(f.getFileName())
                .contentType(f.getContentType())
                .fileSize(f.getFileSize())
                .storageProvider(f.getStorageProvider())
                .checksum(f.getChecksum())
                .referenceId(f.getReferenceId())
                .referenceType(f.getReferenceType())
                .createdAt(f.getCreatedAt())
                .build();
    }
}
