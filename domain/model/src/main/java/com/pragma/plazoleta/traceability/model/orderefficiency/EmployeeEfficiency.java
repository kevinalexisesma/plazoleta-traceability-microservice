package com.pragma.plazoleta.traceability.model.orderefficiency;

import java.time.Duration;

public record EmployeeEfficiency(Long employeeId, int deliveredOrders, Duration averageDuration) {
}
