package com.pragma.plazoleta.traceability.api.dto;

import java.time.Instant;

public record OrderDurationResponse(
        Long orderId,
        Long employeeId,
        Instant createdAt,
        Instant deliveredAt,
        long durationSeconds
) {
}
