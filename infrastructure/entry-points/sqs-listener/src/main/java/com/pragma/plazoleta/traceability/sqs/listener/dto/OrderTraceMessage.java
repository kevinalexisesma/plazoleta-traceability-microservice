package com.pragma.plazoleta.traceability.sqs.listener.dto;

import com.pragma.plazoleta.traceability.model.ordertrace.OrderStatus;

import java.time.Instant;

public record OrderTraceMessage(
        Long orderId,
        Long restaurantId,
        OrderStatus previousStatus,
        OrderStatus newStatus,
        Long employeeId,
        Instant changedAt
) {
}
