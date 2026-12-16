package com.pragma.plazoleta.traceability.sqs.listener;

import com.pragma.plazoleta.traceability.sqs.listener.dto.OrderTraceMessage;
import com.pragma.plazoleta.traceability.sqs.listener.mapper.OrderTraceMessageMapper;
import com.pragma.plazoleta.traceability.usecase.recordordertrace.RecordOrderTraceUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.model.Message;
import tools.jackson.databind.json.JsonMapper;

import java.util.function.Consumer;

@Component
@RequiredArgsConstructor
public class OrderTraceMessageProcessor implements Consumer<Message> {

    private final JsonMapper jsonMapper;
    private final RecordOrderTraceUseCase recordOrderTraceUseCase;

    @Override
    public void accept(Message message) {
        OrderTraceMessage orderTraceMessage = jsonMapper.readValue(message.body(), OrderTraceMessage.class);
        recordOrderTraceUseCase.recordOrderTrace(OrderTraceMessageMapper.toDomain(orderTraceMessage));
    }
}
