package com.pragma.plazoleta.traceability.model.orderefficiency;

import java.time.Duration;
import java.time.Instant;

public record OrderDuration(
        Long orderId,
        Long employeeId,
        Instant createdAt,
        Instant deliveredAt,
        Duration duration
) {
}
