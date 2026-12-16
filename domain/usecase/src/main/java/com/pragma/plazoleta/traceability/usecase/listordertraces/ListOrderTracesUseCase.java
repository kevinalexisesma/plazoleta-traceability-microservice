package com.pragma.plazoleta.traceability.usecase.listordertraces;

import com.pragma.plazoleta.traceability.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.traceability.model.ordertrace.gateways.OrderTraceRepository;
import com.pragma.plazoleta.traceability.model.validation.RequiredFieldValidator;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class ListOrderTracesUseCase {

    private static final String ORDER_ID_FIELD = "orderId";

    private final OrderTraceRepository orderTraceRepository;

    public List<OrderTrace> listOrderTraces(Long orderId) {
        RequiredFieldValidator.validateRequired(ORDER_ID_FIELD, orderId);
        return orderTraceRepository.findByOrderId(orderId);
    }
}
