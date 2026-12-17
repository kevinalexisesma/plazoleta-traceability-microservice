package com.pragma.plazoleta.traceability.api.dto;

import java.util.List;

public record OrderEfficiencyResponse(
        List<OrderDurationResponse> orders,
        List<EmployeeEfficiencyResponse> employeeRanking
) {
}
