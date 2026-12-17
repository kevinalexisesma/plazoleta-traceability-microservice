package com.pragma.plazoleta.traceability.usecase.getorderefficiency;

import com.pragma.plazoleta.traceability.model.exception.DomainValidationException;
import com.pragma.plazoleta.traceability.model.exception.ErrorMessage;
import com.pragma.plazoleta.traceability.model.exception.ExternalServiceException;
import com.pragma.plazoleta.traceability.model.orderefficiency.EmployeeEfficiency;
import com.pragma.plazoleta.traceability.model.orderefficiency.OrderDuration;
import com.pragma.plazoleta.traceability.model.orderefficiency.OrderEfficiency;
import com.pragma.plazoleta.traceability.model.ordertrace.OrderStatus;
import com.pragma.plazoleta.traceability.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.traceability.model.ordertrace.gateways.OrderTraceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetOrderEfficiencyUseCaseTest {

    private static final Long RESTAURANT_ID = 1L;
    private static final Long ORDER_ID = 7L;
    private static final Long CHEF_ID = 20L;
    private static final Instant CREATED_AT = Instant.parse("2026-12-16T10:00:00Z");
    private static final Instant DELIVERED_AT = Instant.parse("2026-12-16T10:25:00Z");

    @Mock
    private OrderTraceRepository orderTraceRepository;

    @InjectMocks
    private GetOrderEfficiencyUseCase getOrderEfficiencyUseCase;

    @Test
    void shouldCalculateTheEfficiencyFromTheRestaurantTraces() {
        when(orderTraceRepository.findByRestaurantId(RESTAURANT_ID)).thenReturn(List.of(
                new OrderTrace(ORDER_ID, RESTAURANT_ID, null, OrderStatus.PENDING, null, CREATED_AT),
                new OrderTrace(ORDER_ID, RESTAURANT_ID, OrderStatus.PENDING, OrderStatus.IN_PREPARATION, CHEF_ID,
                        CREATED_AT.plusSeconds(60)),
                new OrderTrace(ORDER_ID, RESTAURANT_ID, OrderStatus.READY, OrderStatus.DELIVERED, 21L,
                        DELIVERED_AT)));

        OrderEfficiency efficiency = getOrderEfficiencyUseCase.getOrderEfficiency(RESTAURANT_ID);

        Duration duration = Duration.ofMinutes(25);
        assertThat(efficiency.orders())
                .containsExactly(new OrderDuration(ORDER_ID, CHEF_ID, CREATED_AT, DELIVERED_AT, duration));
        assertThat(efficiency.employeeRanking()).containsExactly(new EmployeeEfficiency(CHEF_ID, 1, duration));
    }

    @Test
    void shouldRejectAMissingRestaurantId() {
        assertThatThrownBy(() -> getOrderEfficiencyUseCase.getOrderEfficiency(null))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("restaurantId is required");

        verifyNoInteractions(orderTraceRepository);
    }

    @Test
    void shouldPropagateTheFailureOfTheStorage() {
        ExternalServiceException failure = new ExternalServiceException(
                ErrorMessage.TRACE_STORAGE_UNAVAILABLE.format(), new IllegalStateException("Timeout"));
        when(orderTraceRepository.findByRestaurantId(RESTAURANT_ID)).thenThrow(failure);

        assertThatThrownBy(() -> getOrderEfficiencyUseCase.getOrderEfficiency(RESTAURANT_ID))
                .isSameAs(failure);
    }
}
