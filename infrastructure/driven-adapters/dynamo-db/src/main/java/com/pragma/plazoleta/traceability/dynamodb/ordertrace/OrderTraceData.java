package com.pragma.plazoleta.traceability.dynamodb.ordertrace;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

@Setter
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class OrderTraceData {

    private Long orderId;
    private Long changedAt;
    private String previousStatus;
    private String newStatus;
    private Long employeeId;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id_pedido")
    public Long getOrderId() {
        return orderId;
    }

    @DynamoDbSortKey
    @DynamoDbAttribute("fecha")
    public Long getChangedAt() {
        return changedAt;
    }

    @DynamoDbAttribute("estado_anterior")
    public String getPreviousStatus() {
        return previousStatus;
    }

    @DynamoDbAttribute("estado_nuevo")
    public String getNewStatus() {
        return newStatus;
    }

    @DynamoDbAttribute("id_empleado")
    public Long getEmployeeId() {
        return employeeId;
    }
}
