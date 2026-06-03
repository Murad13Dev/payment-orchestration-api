package com.payment.orchestration.storage.entity;

import com.payment.orchestration.storage.enums.FileReferenceType;
import com.payment.orchestration.storage.enums.StorageProvider;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "stored_files")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoredFile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 500)
    private String fileName;

    @Column(nullable = false, length = 500)
    private String storedName;

    @Column(length = 200)
    private String contentType;

    @Column(nullable = false)
    private Long fileSize;

    @Column(nullable = false, length = 1000)
    private String storagePath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StorageProvider storageProvider = StorageProvider.LOCAL;

    /** SHA-256 hex of file bytes */
    @Column(nullable = false, length = 64)
    private String checksum;

    private UUID referenceId;

    @Enumerated(EnumType.STRING)
    private FileReferenceType referenceType;

    private UUID uploadedBy;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
