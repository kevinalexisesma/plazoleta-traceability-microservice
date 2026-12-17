package com.pragma.plazoleta.traceability.model.ordertrace.gateways;

import com.pragma.plazoleta.traceability.model.ordertrace.OrderTrace;

import java.util.List;

public interface OrderTraceRepository {

    void save(OrderTrace orderTrace);

    List<OrderTrace> findByOrderId(Long orderId);

    List<OrderTrace> findByRestaurantId(Long restaurantId);
}
