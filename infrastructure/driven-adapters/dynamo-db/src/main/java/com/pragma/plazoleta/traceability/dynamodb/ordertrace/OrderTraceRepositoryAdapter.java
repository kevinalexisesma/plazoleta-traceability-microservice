package com.pragma.plazoleta.traceability.dynamodb.ordertrace;

import com.pragma.plazoleta.traceability.dynamodb.mapper.OrderTraceDataMapper;
import com.pragma.plazoleta.traceability.model.exception.ErrorMessage;
import com.pragma.plazoleta.traceability.model.exception.ExternalServiceException;
import com.pragma.plazoleta.traceability.model.ordertrace.OrderTrace;
import com.pragma.plazoleta.traceability.model.ordertrace.gateways.OrderTraceRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.List;

@Component
public class OrderTraceRepositoryAdapter implements OrderTraceRepository {

    private final DynamoDbTable<OrderTraceData> orderTraceTable;
    private final DynamoDbIndex<OrderTraceData> restaurantIndex;

    public OrderTraceRepositoryAdapter(DynamoDbEnhancedClient dynamoDbEnhancedClient,
                                       @Value("${adapter.dynamodb.traces-table}") String tracesTable) {
        this.orderTraceTable = dynamoDbEnhancedClient.table(tracesTable, TableSchema.fromBean(OrderTraceData.class));
        this.restaurantIndex = orderTraceTable.index(OrderTraceData.RESTAURANT_INDEX);
    }

    @Override
    public void save(OrderTrace orderTrace) {
        try {
            orderTraceTable.putItem(OrderTraceDataMapper.toData(orderTrace));
        } catch (SdkException exception) {
            throw storageUnavailable(exception);
        }
    }

    @Override
    public List<OrderTrace> findByOrderId(Long orderId) {
        QueryConditional sameOrder = QueryConditional.keyEqualTo(key -> key.partitionValue(orderId));
        try {
            return orderTraceTable.query(sameOrder).items().stream()
                    .map(OrderTraceDataMapper::toDomain)
                    .toList();
        } catch (SdkException exception) {
            throw storageUnavailable(exception);
        }
    }

    @Override
    public List<OrderTrace> findByRestaurantId(Long restaurantId) {
        QueryConditional sameRestaurant = QueryConditional.keyEqualTo(key -> key.partitionValue(restaurantId));
        try {
            return restaurantIndex.query(sameRestaurant).stream()
                    .map(Page::items)
                    .flatMap(List::stream)
                    .map(OrderTraceDataMapper::toDomain)
                    .toList();
        } catch (SdkException exception) {
            throw storageUnavailable(exception);
        }
    }

    private static ExternalServiceException storageUnavailable(SdkException exception) {
        return new ExternalServiceException(ErrorMessage.TRACE_STORAGE_UNAVAILABLE.format(), exception);
    }
}
