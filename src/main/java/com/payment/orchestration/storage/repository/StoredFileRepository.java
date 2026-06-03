package com.payment.orchestration.storage.repository;

import com.payment.orchestration.storage.entity.StoredFile;
import com.payment.orchestration.storage.enums.FileReferenceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface StoredFileRepository extends JpaRepository<StoredFile, UUID> {

    List<StoredFile> findByReferenceIdAndReferenceType(UUID referenceId, FileReferenceType referenceType);
}
