package com.pragma.plazoleta.traceability.model.orderefficiency;

import com.pragma.plazoleta.traceability.model.ordertrace.OrderStatus;
import com.pragma.plazoleta.traceability.model.ordertrace.OrderTrace;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderEfficiencyCalculatorTest {

    private static final Long RESTAURANT_ID = 1L;
    private static final Long CHEF_ID = 20L;
    private static final Long OTHER_CHEF_ID = 21L;
    private static final Long DELIVERING_EMPLOYEE_ID = 22L;
    private static final Instant START = Instant.parse("2026-12-16T10:00:00Z");

    private static OrderTrace trace(Long orderId, OrderStatus previousStatus, OrderStatus newStatus,
                                    Long employeeId, int minute) {
        return new OrderTrace(orderId, RESTAURANT_ID, previousStatus, newStatus, employeeId,
                START.plus(Duration.ofMinutes(minute)));
    }

    private static List<OrderTrace> deliveredOrder(Long orderId, Long chefId, int createdMinute, int deliveredMinute) {
        return List.of(
                trace(orderId, null, OrderStatus.PENDING, null, createdMinute),
                trace(orderId, OrderStatus.PENDING, OrderStatus.IN_PREPARATION, chefId, createdMinute + 1),
                trace(orderId, OrderStatus.IN_PREPARATION, OrderStatus.READY, chefId, deliveredMinute - 1),
                trace(orderId, OrderStatus.READY, OrderStatus.DELIVERED, DELIVERING_EMPLOYEE_ID, deliveredMinute));
    }

    private static List<OrderTrace> join(List<List<OrderTrace>> ordersTraces) {
        List<OrderTrace> traces = new ArrayList<>();
        ordersTraces.forEach(traces::addAll);
        return traces;
    }

    @Test
    void shouldMeasureTheDeliveredOrderFromItsCreationToItsDeliveryAndCreditTheChef() {
        OrderEfficiency efficiency = OrderEfficiencyCalculator.calculate(deliveredOrder(7L, CHEF_ID, 0, 25));

        assertThat(efficiency.orders()).containsExactly(new OrderDuration(
                7L, CHEF_ID, START, START.plus(Duration.ofMinutes(25)), Duration.ofMinutes(25)));
        assertThat(efficiency.employeeRanking())
                .containsExactly(new EmployeeEfficiency(CHEF_ID, 1, Duration.ofMinutes(25)));
    }

    @Test
    void shouldLeaveOutTheOrdersThatWereNotDelivered() {
        List<OrderTrace> traces = List.of(
                trace(8L, null, OrderStatus.PENDING, null, 0),
                trace(8L, OrderStatus.PENDING, OrderStatus.CANCELLED, null, 2),
                trace(9L, null, OrderStatus.PENDING, null, 0),
                trace(9L, OrderStatus.PENDING, OrderStatus.IN_PREPARATION, CHEF_ID, 1),
                trace(9L, OrderStatus.IN_PREPARATION, OrderStatus.READY, CHEF_ID, 10));

        OrderEfficiency efficiency = OrderEfficiencyCalculator.calculate(traces);

        assertThat(efficiency.orders()).isEmpty();
        assertThat(efficiency.employeeRanking()).isEmpty();
    }

    @Test
    void shouldLeaveOutTheDeliveredOrdersWithoutTheCreationTrace() {
        List<OrderTrace> traces = deliveredOrder(7L, CHEF_ID, 0, 25).subList(1, 4);

        assertThat(OrderEfficiencyCalculator.calculate(traces).orders()).isEmpty();
    }

    @Test
    void shouldLeaveOutTheDeliveredOrdersWithoutTheAssignmentTrace() {
        List<OrderTrace> order = deliveredOrder(7L, CHEF_ID, 0, 25);
        List<OrderTrace> traces = List.of(order.get(0), order.get(2), order.get(3));

        assertThat(OrderEfficiencyCalculator.calculate(traces).orders()).isEmpty();
    }

    @Test
    void shouldListTheOrdersFromTheSlowestToTheFastestAndTiesByOrderId() {
        List<OrderTrace> traces = join(List.of(
                deliveredOrder(7L, CHEF_ID, 0, 10),
                deliveredOrder(8L, CHEF_ID, 0, 30),
                deliveredOrder(6L, CHEF_ID, 5, 15)));

        OrderEfficiency efficiency = OrderEfficiencyCalculator.calculate(traces);

        assertThat(efficiency.orders())
                .extracting(OrderDuration::orderId)
                .containsExactly(8L, 6L, 7L);
    }

    @Test
    void shouldRankTheChefsByTheirAverageTimeFromTheLowestToTheHighest() {
        List<OrderTrace> traces = join(List.of(
                deliveredOrder(7L, CHEF_ID, 0, 10),
                deliveredOrder(8L, CHEF_ID, 0, 30),
                deliveredOrder(9L, OTHER_CHEF_ID, 0, 15)));

        OrderEfficiency efficiency = OrderEfficiencyCalculator.calculate(traces);

        assertThat(efficiency.employeeRanking()).containsExactly(
                new EmployeeEfficiency(OTHER_CHEF_ID, 1, Duration.ofMinutes(15)),
                new EmployeeEfficiency(CHEF_ID, 2, Duration.ofMinutes(20)));
    }

    @Test
    void shouldBreakRankingTiesByEmployeeId() {
        List<OrderTrace> traces = join(List.of(
                deliveredOrder(7L, OTHER_CHEF_ID, 0, 10),
                deliveredOrder(8L, CHEF_ID, 0, 10)));

        OrderEfficiency efficiency = OrderEfficiencyCalculator.calculate(traces);

        assertThat(efficiency.employeeRanking())
                .extracting(EmployeeEfficiency::employeeId)
                .containsExactly(CHEF_ID, OTHER_CHEF_ID);
    }

    @Test
    void shouldReturnAnEmptyEfficiencyWithoutTraces() {
        OrderEfficiency efficiency = OrderEfficiencyCalculator.calculate(List.of());

        assertThat(efficiency.orders()).isEmpty();
        assertThat(efficiency.employeeRanking()).isEmpty();
    }
}
