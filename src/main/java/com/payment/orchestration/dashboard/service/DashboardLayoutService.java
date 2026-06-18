package com.payment.orchestration.dashboard.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.orchestration.common.exception.BusinessException;
import com.payment.orchestration.common.exception.ErrorCode;
import com.payment.orchestration.dashboard.entity.DashboardLayout;
import com.payment.orchestration.dashboard.repository.DashboardLayoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Manages the per-admin dashboard layout document.
 * The layout JSON is treated as an opaque document owned by the frontend
 * (widget keys, positions, sizes, settings). We only validate that it is a JSON object.
 */
@Service
@RequiredArgsConstructor
public class DashboardLayoutService {

    private final DashboardLayoutRepository repository;
    private final ObjectMapper objectMapper;

    /** Returns the saved layout for the user, or {@code null} if none is saved (frontend applies default). */
    @Transactional(readOnly = true)
    public JsonNode getLayout(UUID adminUserId) {
        return repository.findByAdminUserId(adminUserId)
                .map(this::parse)
                .orElse(null);
    }

    @Transactional
    public JsonNode saveLayout(UUID adminUserId, JsonNode layout) {
        if (layout == null || !layout.isObject()) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Layout must be a JSON object.");
        }
        String json = layout.toString();
        DashboardLayout entity = repository.findByAdminUserId(adminUserId)
                .orElseGet(() -> DashboardLayout.builder().adminUserId(adminUserId).build());
        entity.setLayoutJson(json);
        repository.save(entity);
        return layout;
    }

    /** Resets the user to the system default by removing their saved layout. */
    @Transactional
    public void resetLayout(UUID adminUserId) {
        repository.deleteByAdminUserId(adminUserId);
    }

    private JsonNode parse(DashboardLayout entity) {
        try {
            return objectMapper.readTree(entity.getLayoutJson());
        } catch (Exception e) {
            // Corrupt persisted layout — treat as "no layout" so the user falls back to default.
            return null;
        }
    }
}
