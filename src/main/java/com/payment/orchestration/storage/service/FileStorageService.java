package com.payment.orchestration.storage.service;

import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.storage.adapter.FileStorageAdapter;
import com.payment.orchestration.storage.adapter.local.LocalFileStorageAdapter;
import com.payment.orchestration.storage.dto.FileUploadResponse;
import com.payment.orchestration.storage.entity.StoredFile;
import com.payment.orchestration.storage.enums.FileReferenceType;
import com.payment.orchestration.storage.enums.StorageProvider;
import com.payment.orchestration.storage.repository.StoredFileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    @Value("${app.storage.provider:LOCAL}")
    private StorageProvider activeProvider;

    private final LocalFileStorageAdapter localAdapter;
    private final StoredFileRepository    fileRepository;

    @Transactional
    public FileUploadResponse store(MultipartFile file,
                                     UUID uploadedBy,
                                     UUID referenceId,
                                     FileReferenceType referenceType) {
        try {
            byte[] bytes = file.getBytes();
            String checksum = sha256Hex(bytes);

            String ext        = extension(file.getOriginalFilename());
            String storedName = UUID.randomUUID() + (ext.isEmpty() ? "" : "." + ext);

            FileStorageAdapter adapter = resolveAdapter();
            String path = adapter.store(storedName, file.getContentType(),
                    file.getInputStream());

            StoredFile stored = fileRepository.save(StoredFile.builder()
                    .fileName(file.getOriginalFilename())
                    .storedName(storedName)
                    .contentType(file.getContentType())
                    .fileSize(file.getSize())
                    .storagePath(path)
                    .storageProvider(adapter.provider())
                    .checksum(checksum)
                    .referenceId(referenceId)
                    .referenceType(referenceType)
                    .uploadedBy(uploadedBy)
                    .build());

            log.info("File stored: id={} name={} size={} provider={}",
                    stored.getId(), stored.getFileName(), stored.getFileSize(), adapter.provider());
            return FileUploadResponse.from(stored);

        } catch (Exception e) {
            throw new RuntimeException("File upload failed: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public Resource load(UUID fileId) {
        StoredFile file = findOrThrow(fileId);
        return resolveAdapter().load(file.getStoragePath());
    }

    @Transactional
    public void delete(UUID fileId) {
        StoredFile file = findOrThrow(fileId);
        resolveAdapter().delete(file.getStoragePath());
        fileRepository.delete(file);
    }

    @Transactional(readOnly = true)
    public List<FileUploadResponse> listByReference(UUID referenceId, FileReferenceType referenceType) {
        return fileRepository.findByReferenceIdAndReferenceType(referenceId, referenceType)
                .stream().map(FileUploadResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public FileUploadResponse getById(UUID fileId) {
        return FileUploadResponse.from(findOrThrow(fileId));
    }

    // -------------------------------------------------------------------------

    private FileStorageAdapter resolveAdapter() {
        // Currently only LOCAL is implemented; S3 is a placeholder
        return localAdapter;
    }

    private StoredFile findOrThrow(UUID id) {
        return fileRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "File not found"));
    }

    private String extension(String fileName) {
        if (fileName == null) return "";
        int dot = fileName.lastIndexOf('.');
        return dot >= 0 ? fileName.substring(dot + 1).toLowerCase() : "";
    }

    private String sha256Hex(byte[] data) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
