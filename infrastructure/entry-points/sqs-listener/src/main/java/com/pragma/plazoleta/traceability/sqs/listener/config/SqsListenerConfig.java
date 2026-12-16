package com.pragma.plazoleta.traceability.sqs.listener.config;

import com.pragma.plazoleta.traceability.sqs.listener.OrderTraceMessageProcessor;
import com.pragma.plazoleta.traceability.sqs.listener.helper.SqsListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.SqsClientBuilder;

import java.net.URI;

@Configuration
public class SqsListenerConfig {

    @Bean
    public SqsClient sqsClient(SqsListenerProperties properties) {
        SqsClientBuilder builder = SqsClient.builder()
                .region(Region.of(properties.region()));
        if (properties.endpoint() != null && !properties.endpoint().isBlank()) {
            builder.endpointOverride(URI.create(properties.endpoint()));
        }
        return builder.build();
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    public SqsListener sqsListener(SqsClient sqsClient,
                                   SqsListenerProperties properties,
                                   OrderTraceMessageProcessor orderTraceMessageProcessor) {
        return new SqsListener(sqsClient, properties, orderTraceMessageProcessor);
    }
}
