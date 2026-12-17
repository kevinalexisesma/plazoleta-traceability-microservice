package com.pragma.plazoleta.traceability.sqs.listener.mapper;

import com.pragma.plazoleta.traceability.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.traceability.sqs.listener.dto.OrderTraceMessage;

public final class OrderTraceMessageMapper {

    private OrderTraceMessageMapper() {}

    public static OrderTrace toDomain(OrderTraceMessage message) {
        return OrderTrace.builder()
                .orderId(message.orderId())
                .restaurantId(message.restaurantId())
                .previousStatus(message.previousStatus())
                .newStatus(message.newStatus())
                .employeeId(message.employeeId())
                .changedAt(message.changedAt())
                .build();
    }
}
