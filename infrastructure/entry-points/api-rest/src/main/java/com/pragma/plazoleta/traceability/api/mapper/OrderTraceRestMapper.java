package com.pragma.plazoleta.traceability.api.mapper;

import com.pragma.plazoleta.traceability.api.dto.OrderTraceResponse;
import com.pragma.plazoleta.traceability.model.ordertrace.OrderTrace;

import java.util.List;

public final class OrderTraceRestMapper {

    private OrderTraceRestMapper() {}

    public static List<OrderTraceResponse> toResponse(List<OrderTrace> orderTraces) {
        return orderTraces.stream()
                .map(orderTrace -> new OrderTraceResponse(
                        orderTrace.getOrderId(),
                        orderTrace.getPreviousStatus(),
                        orderTrace.getNewStatus(),
                        orderTrace.getEmployeeId(),
                        orderTrace.getChangedAt()))
                .toList();
    }
}
