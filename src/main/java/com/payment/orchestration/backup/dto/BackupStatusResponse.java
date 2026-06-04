package com.payment.orchestration.backup.dto;

import java.util.Map;

public record BackupStatusResponse(
        String                             overallHealth,
        Map<String, BackupRecordResponse>  latestPerType,
        String                             restoreRunbookHint
) {}
