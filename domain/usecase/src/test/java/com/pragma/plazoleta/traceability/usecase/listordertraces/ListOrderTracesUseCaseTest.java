package com.pragma.plazoleta.traceability.usecase.listordertraces;

import com.pragma.plazoleta.traceability.model.exception.DomainValidationException;
import com.pragma.plazoleta.traceability.model.exception.ErrorMessage;
import com.pragma.plazoleta.traceability.model.exception.ExternalServiceException;
import com.pragma.plazoleta.traceability.model.ordertrace.OrderStatus;
import com.pragma.plazoleta.traceability.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.traceability.model.ordertrace.gateways.OrderTraceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListOrderTracesUseCaseTest {

    private static final Long ORDER_ID = 7L;

    @Mock
    private OrderTraceRepository orderTraceRepository;

    @InjectMocks
    private ListOrderTracesUseCase listOrderTracesUseCase;

    @Test
    void shouldReturnTheTracesOfTheOrder() {
        List<OrderTrace> traces = List.of(
                new OrderTrace(ORDER_ID, 1L, null, OrderStatus.PENDING, null, Instant.parse("2026-12-16T10:00:00Z")));
        when(orderTraceRepository.findByOrderId(ORDER_ID)).thenReturn(traces);

        List<OrderTrace> result = listOrderTracesUseCase.listOrderTraces(ORDER_ID);

        assertThat(result).isSameAs(traces);
    }

    @Test
    void shouldRejectAMissingOrderId() {
        assertThatThrownBy(() -> listOrderTracesUseCase.listOrderTraces(null))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("orderId is required");

        verifyNoInteractions(orderTraceRepository);
    }

    @Test
    void shouldPropagateTheFailureOfTheStorage() {
        ExternalServiceException failure = new ExternalServiceException(
                ErrorMessage.TRACE_STORAGE_UNAVAILABLE.format(), new IllegalStateException("Timeout"));
        when(orderTraceRepository.findByOrderId(ORDER_ID)).thenThrow(failure);

        assertThatThrownBy(() -> listOrderTracesUseCase.listOrderTraces(ORDER_ID))
                .isSameAs(failure);
    }
}
