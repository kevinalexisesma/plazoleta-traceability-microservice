package com.pragma.plazoleta.traceability.usecase.recordordertrace;

import com.pragma.plazoleta.traceability.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.traceability.model.ordertrace.gateways.OrderTraceRepository;
import com.pragma.plazoleta.traceability.model.validation.RequiredFieldValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RecordOrderTraceUseCase {

    private static final String ORDER_ID_FIELD = "orderId";
    private static final String RESTAURANT_ID_FIELD = "restaurantId";
    private static final String NEW_STATUS_FIELD = "newStatus";
    private static final String CHANGED_AT_FIELD = "changedAt";

    private final OrderTraceRepository orderTraceRepository;

    public void recordOrderTrace(OrderTrace orderTrace) {
        RequiredFieldValidator.validateRequired(ORDER_ID_FIELD, orderTrace.getOrderId());
        RequiredFieldValidator.validateRequired(RESTAURANT_ID_FIELD, orderTrace.getRestaurantId());
        RequiredFieldValidator.validateRequired(NEW_STATUS_FIELD, orderTrace.getNewStatus());
        RequiredFieldValidator.validateRequired(CHANGED_AT_FIELD, orderTrace.getChangedAt());
        orderTraceRepository.save(orderTrace);
    }
}
