package com.pragma.plazoleta.traceability.api.dto;

public record EmployeeEfficiencyResponse(Long employeeId, int deliveredOrders, long averageDurationSeconds) {
}
