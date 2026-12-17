package com.pragma.plazoleta.traceability.usecase.recordordertrace;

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

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class RecordOrderTraceUseCaseTest {

    private static final Instant CHANGED_AT = Instant.parse("2026-12-16T10:05:00.123Z");

    @Mock
    private OrderTraceRepository orderTraceRepository;

    @InjectMocks
    private RecordOrderTraceUseCase recordOrderTraceUseCase;

    private static OrderTrace validTrace() {
        return new OrderTrace(7L, 1L, OrderStatus.PENDING, OrderStatus.IN_PREPARATION, 20L, CHANGED_AT);
    }

    @Test
    void shouldSaveTheTrace() {
        OrderTrace orderTrace = validTrace();

        recordOrderTraceUseCase.recordOrderTrace(orderTrace);

        verify(orderTraceRepository).save(orderTrace);
    }

    @Test
    void shouldSaveTheCreationOfAnOrderWithoutPreviousStatusNorEmployee() {
        OrderTrace creation = new OrderTrace(7L, 1L, null, OrderStatus.PENDING, null, CHANGED_AT);

        recordOrderTraceUseCase.recordOrderTrace(creation);

        verify(orderTraceRepository).save(creation);
    }

    @Test
    void shouldRejectATraceWithoutOrderId() {
        OrderTrace orderTrace = validTrace().toBuilder().orderId(null).build();

        assertThatThrownBy(() -> recordOrderTraceUseCase.recordOrderTrace(orderTrace))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("orderId is required");

        verifyNoInteractions(orderTraceRepository);
    }

    @Test
    void shouldRejectATraceWithoutRestaurantId() {
        OrderTrace orderTrace = validTrace().toBuilder().restaurantId(null).build();

        assertThatThrownBy(() -> recordOrderTraceUseCase.recordOrderTrace(orderTrace))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("restaurantId is required");

        verifyNoInteractions(orderTraceRepository);
    }

    @Test
    void shouldRejectATraceWithoutNewStatus() {
        OrderTrace orderTrace = validTrace().toBuilder().newStatus(null).build();

        assertThatThrownBy(() -> recordOrderTraceUseCase.recordOrderTrace(orderTrace))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("newStatus is required");

        verifyNoInteractions(orderTraceRepository);
    }

    @Test
    void shouldRejectATraceWithoutDate() {
        OrderTrace orderTrace = validTrace().toBuilder().changedAt(null).build();

        assertThatThrownBy(() -> recordOrderTraceUseCase.recordOrderTrace(orderTrace))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("changedAt is required");

        verifyNoInteractions(orderTraceRepository);
    }

    @Test
    void shouldPropagateTheFailureOfTheStorage() {
        OrderTrace orderTrace = validTrace();
        ExternalServiceException failure = new ExternalServiceException(
                ErrorMessage.TRACE_STORAGE_UNAVAILABLE.format(), new IllegalStateException("Timeout"));
        doThrow(failure).when(orderTraceRepository).save(orderTrace);

        assertThatThrownBy(() -> recordOrderTraceUseCase.recordOrderTrace(orderTrace))
                .isSameAs(failure);
    }
}
