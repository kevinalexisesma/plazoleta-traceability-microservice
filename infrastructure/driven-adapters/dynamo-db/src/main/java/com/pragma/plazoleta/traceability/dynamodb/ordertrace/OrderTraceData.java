package com.pragma.plazoleta.traceability.dynamodb.ordertrace;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

@Setter
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class OrderTraceData {

    public static final String RESTAURANT_INDEX = "id_restaurante-fecha-index";

    private Long orderId;
    private Long changedAt;
    private Long restaurantId;
    private String previousStatus;
    private String newStatus;
    private Long employeeId;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("id_pedido")
    public Long getOrderId() {
        return orderId;
    }

    @DynamoDbSortKey
    @DynamoDbSecondarySortKey(indexNames = RESTAURANT_INDEX)
    @DynamoDbAttribute("fecha")
    public Long getChangedAt() {
        return changedAt;
    }

    @DynamoDbSecondaryPartitionKey(indexNames = RESTAURANT_INDEX)
    @DynamoDbAttribute("id_restaurante")
    public Long getRestaurantId() {
        return restaurantId;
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
