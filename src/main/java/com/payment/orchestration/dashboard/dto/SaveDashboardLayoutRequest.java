package com.payment.orchestration.dashboard.dto;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;

/** Request body for saving a dashboard layout. {@code layout} is an opaque JSON object owned by the frontend. */
public record SaveDashboardLayoutRequest(@NotNull JsonNode layout) {}
