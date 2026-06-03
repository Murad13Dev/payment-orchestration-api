package com.payment.orchestration.storage.adapter.local;

import com.payment.orchestration.storage.adapter.FileStorageAdapter;
import com.payment.orchestration.storage.enums.StorageProvider;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Slf4j
@Component
public class LocalFileStorageAdapter implements FileStorageAdapter {

    @Value("${app.storage.local.path:./uploads}")
    private String uploadDir;

    private Path basePath;

    @PostConstruct
    void init() {
        basePath = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(basePath);
            log.info("Local file storage initialised at: {}", basePath);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create upload directory: " + basePath, e);
        }
    }

    @Override
    public StorageProvider provider() {
        return StorageProvider.LOCAL;
    }

    @Override
    public String store(String storedName, String contentType, InputStream inputStream) {
        Path targetPath = basePath.resolve(storedName);
        try {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            return targetPath.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + storedName, e);
        }
    }

    @Override
    public Resource load(String storagePath) {
        Path path = Paths.get(storagePath);
        Resource resource = new FileSystemResource(path);
        if (!resource.exists()) {
            throw new RuntimeException("File not found: " + storagePath);
        }
        return resource;
    }

    @Override
    public void delete(String storagePath) {
        try {
            Files.deleteIfExists(Paths.get(storagePath));
        } catch (IOException e) {
            log.warn("Failed to delete file: {}", storagePath);
        }
    }
}
