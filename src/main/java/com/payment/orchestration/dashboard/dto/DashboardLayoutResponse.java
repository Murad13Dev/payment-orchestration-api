package com.payment.orchestration.dashboard.dto;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Wraps the layout document. {@code layout} is {@code null} when the user has no saved
 * layout — the frontend then applies the system default.
 */
public record DashboardLayoutResponse(JsonNode layout) {}
