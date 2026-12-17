package com.pragma.plazoleta.traceability.api.handler;

import com.pragma.plazoleta.traceability.api.error.ApiErrorMessage;
import com.pragma.plazoleta.traceability.api.mapper.OrderEfficiencyRestMapper;
import com.pragma.plazoleta.traceability.api.mapper.OrderTraceRestMapper;
import com.pragma.plazoleta.traceability.api.router.OrderTraceRouterRest;
import com.pragma.plazoleta.traceability.model.orderefficiency.OrderEfficiency;
import com.pragma.plazoleta.traceability.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.traceability.usecase.getorderefficiency.GetOrderEfficiencyUseCase;
import com.pragma.plazoleta.traceability.usecase.listordertraces.ListOrderTracesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderTraceHandler {

    private final ListOrderTracesUseCase listOrderTracesUseCase;
    private final GetOrderEfficiencyUseCase getOrderEfficiencyUseCase;

    public ServerResponse listOrderTraces(ServerRequest request) {
        Long orderId = QueryParamReader.readId(
                request, OrderTraceRouterRest.ORDER_ID_PARAMETER, ApiErrorMessage.INVALID_ORDER_ID);
        List<OrderTrace> orderTraces = listOrderTracesUseCase.listOrderTraces(orderId);

        return ServerResponse.ok()
                .body(OrderTraceRestMapper.toResponse(orderTraces));
    }

    public ServerResponse getOrderEfficiency(ServerRequest request) {
        Long restaurantId = QueryParamReader.readId(
                request, OrderTraceRouterRest.RESTAURANT_ID_PARAMETER, ApiErrorMessage.INVALID_RESTAURANT_ID);
        OrderEfficiency orderEfficiency = getOrderEfficiencyUseCase.getOrderEfficiency(restaurantId);

        return ServerResponse.ok()
                .body(OrderEfficiencyRestMapper.toResponse(orderEfficiency));
    }
}
