package com.pragma.plazoleta.traceability.model.ordertrace;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@Builder(toBuilder = true)
public class OrderTrace {

    private Long orderId;
    private Long restaurantId;
    private OrderStatus previousStatus;
    private OrderStatus newStatus;
    private Long employeeId;
    private Instant changedAt;
}
