package com.payment.orchestration.storage.adapter.s3;

import com.payment.orchestration.storage.adapter.FileStorageAdapter;
import com.payment.orchestration.storage.enums.StorageProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.InputStream;

/**
 * Placeholder S3 adapter.
 * Activate with: app.storage.provider=S3
 * Implement using AWS SDK v2 or MinIO client when needed.
 */
@Component
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "S3")
public class S3FileStorageAdapter implements FileStorageAdapter {

    @Override
    public StorageProvider provider() {
        return StorageProvider.S3;
    }

    @Override
    public String store(String storedName, String contentType, InputStream inputStream) {
        throw new UnsupportedOperationException(
                "S3 storage not yet implemented. Add AWS SDK dependency and configure credentials.");
    }

    @Override
    public Resource load(String storagePath) {
        throw new UnsupportedOperationException("S3 storage not yet implemented.");
    }

    @Override
    public void delete(String storagePath) {
        throw new UnsupportedOperationException("S3 storage not yet implemented.");
    }
}
