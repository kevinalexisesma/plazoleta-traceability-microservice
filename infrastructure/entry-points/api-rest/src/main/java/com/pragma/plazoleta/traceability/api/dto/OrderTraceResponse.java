package com.pragma.plazoleta.traceability.api.dto;

import com.pragma.plazoleta.traceability.model.ordertrace.OrderStatus;

import java.time.Instant;

public record OrderTraceResponse(
        Long orderId,
        OrderStatus previousStatus,
        OrderStatus newStatus,
        Long employeeId,
        Instant changedAt
) {
}
