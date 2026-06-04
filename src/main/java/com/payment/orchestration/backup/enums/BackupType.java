package com.payment.orchestration.backup.enums;

public enum BackupType {
    DB_FULL,       // full PostgreSQL dump (pg_dump / pg_basebackup)
    DB_WAL,        // WAL archiving / continuous backup
    FILE_STORAGE   // file storage (S3 versioning, local file archive)
}
