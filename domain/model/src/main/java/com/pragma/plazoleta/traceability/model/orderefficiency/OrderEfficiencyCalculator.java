package com.pragma.plazoleta.traceability.model.orderefficiency;

import com.pragma.plazoleta.traceability.model.ordertrace.OrderStatus;
import com.pragma.plazoleta.traceability.model.ordertrace.OrderTrace;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public final class OrderEfficiencyCalculator {

    private OrderEfficiencyCalculator() {
    }

    public static OrderEfficiency calculate(List<OrderTrace> restaurantTraces) {
        List<OrderDuration> deliveredOrders = restaurantTraces.stream()
                .collect(Collectors.groupingBy(OrderTrace::getOrderId))
                .values().stream()
                .map(OrderEfficiencyCalculator::toOrderDuration)
                .flatMap(Optional::stream)
                .sorted(Comparator.comparing(OrderDuration::duration).reversed()
                        .thenComparing(OrderDuration::orderId))
                .toList();

        return new OrderEfficiency(deliveredOrders, rankEmployees(deliveredOrders));
    }

    private static Optional<OrderDuration> toOrderDuration(List<OrderTrace> orderTraces) {
        Optional<OrderTrace> creation = findChangeTo(orderTraces, OrderStatus.PENDING);
        Optional<OrderTrace> assignment = findChangeTo(orderTraces, OrderStatus.IN_PREPARATION);
        Optional<OrderTrace> delivery = findChangeTo(orderTraces, OrderStatus.DELIVERED);
        if (creation.isEmpty() || assignment.isEmpty() || delivery.isEmpty()) {
            return Optional.empty();
        }
        Instant createdAt = creation.get().getChangedAt();
        Instant deliveredAt = delivery.get().getChangedAt();

        return Optional.of(new OrderDuration(
                delivery.get().getOrderId(),
                assignment.get().getEmployeeId(),
                createdAt,
                deliveredAt,
                Duration.between(createdAt, deliveredAt)
        ));
    }

    private static Optional<OrderTrace> findChangeTo(List<OrderTrace> orderTraces, OrderStatus newStatus) {
        return orderTraces.stream()
                .filter(orderTrace -> orderTrace.getNewStatus() == newStatus)
                .findFirst();
    }

    private static List<EmployeeEfficiency> rankEmployees(List<OrderDuration> deliveredOrders) {
        return deliveredOrders.stream()
                .collect(Collectors.groupingBy(OrderDuration::employeeId))
                .entrySet().stream()
                .map(employeeOrders -> toEmployeeEfficiency(employeeOrders.getKey(), employeeOrders.getValue()))
                .sorted(Comparator.comparing(EmployeeEfficiency::averageDuration)
                        .thenComparing(EmployeeEfficiency::employeeId))
                .toList();
    }

    private static EmployeeEfficiency toEmployeeEfficiency(Long employeeId, List<OrderDuration> employeeOrders) {
        Duration totalDuration = employeeOrders.stream()
                .map(OrderDuration::duration)
                .reduce(Duration.ZERO, Duration::plus);
        int deliveredOrders = employeeOrders.size();

        return new EmployeeEfficiency(employeeId, deliveredOrders, totalDuration.dividedBy(deliveredOrders));
    }
}
