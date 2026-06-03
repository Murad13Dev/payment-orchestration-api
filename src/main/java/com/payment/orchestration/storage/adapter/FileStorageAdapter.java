package com.payment.orchestration.storage.adapter;

import com.payment.orchestration.storage.enums.StorageProvider;
import org.springframework.core.io.Resource;

import java.io.InputStream;

public interface FileStorageAdapter {

    StorageProvider provider();

    /**
     * Stores file bytes and returns the path in the storage system.
     *
     * @param storedName  unique file name (UUID-based) for storage
     * @param contentType MIME type
     * @param inputStream file bytes
     * @return storage path (relative for LOCAL, S3 key for S3)
     */
    String store(String storedName, String contentType, InputStream inputStream);

    /**
     * Loads a file for download.
     *
     * @param storagePath path returned by store()
     */
    Resource load(String storagePath);

    /**
     * Permanently deletes a file from storage.
     */
    void delete(String storagePath);
}
