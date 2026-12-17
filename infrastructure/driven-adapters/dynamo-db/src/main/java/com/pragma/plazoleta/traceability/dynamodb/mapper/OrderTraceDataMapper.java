package com.pragma.plazoleta.traceability.dynamodb.mapper;

import com.pragma.plazoleta.traceability.dynamodb.ordertrace.OrderTraceData;
import com.pragma.plazoleta.traceability.model.ordertrace.OrderStatus;
import com.pragma.plazoleta.traceability.model.ordertrace.OrderTrace;

import java.time.Instant;

public final class OrderTraceDataMapper {

    private OrderTraceDataMapper() {}

    public static OrderTraceData toData(OrderTrace orderTrace) {
        return new OrderTraceData(
                orderTrace.getOrderId(),
                orderTrace.getChangedAt().toEpochMilli(),
                orderTrace.getRestaurantId(),
                orderTrace.getPreviousStatus() == null ? null : orderTrace.getPreviousStatus().name(),
                orderTrace.getNewStatus().name(),
                orderTrace.getEmployeeId()
        );
    }

    public static OrderTrace toDomain(OrderTraceData data) {
        return OrderTrace.builder()
                .orderId(data.getOrderId())
                .restaurantId(data.getRestaurantId())
                .previousStatus(data.getPreviousStatus() == null ? null : OrderStatus.valueOf(data.getPreviousStatus()))
                .newStatus(OrderStatus.valueOf(data.getNewStatus()))
                .employeeId(data.getEmployeeId())
                .changedAt(Instant.ofEpochMilli(data.getChangedAt()))
                .build();
    }
}
