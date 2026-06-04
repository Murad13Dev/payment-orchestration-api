package com.payment.orchestration.release.checklist;

import java.util.List;

public record ReleaseChecklist(
        String       id,
        String       title,
        String       description,
        List<String> items
) {}
