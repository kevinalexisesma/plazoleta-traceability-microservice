package com.pragma.plazoleta.traceability.usecase.getorderefficiency;

import com.pragma.plazoleta.traceability.model.orderefficiency.OrderEfficiency;
import com.pragma.plazoleta.traceability.model.orderefficiency.OrderEfficiencyCalculator;
import com.pragma.plazoleta.traceability.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.traceability.model.ordertrace.gateways.OrderTraceRepository;
import com.pragma.plazoleta.traceability.model.validation.RequiredFieldValidator;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetOrderEfficiencyUseCase {

    private static final String RESTAURANT_ID_FIELD = "restaurantId";

    private final OrderTraceRepository orderTraceRepository;

    public OrderEfficiency getOrderEfficiency(Long restaurantId) {
        RequiredFieldValidator.validateRequired(RESTAURANT_ID_FIELD, restaurantId);
        List<OrderTrace> restaurantTraces = orderTraceRepository.findByRestaurantId(restaurantId);

        return OrderEfficiencyCalculator.calculate(restaurantTraces);
    }
}
