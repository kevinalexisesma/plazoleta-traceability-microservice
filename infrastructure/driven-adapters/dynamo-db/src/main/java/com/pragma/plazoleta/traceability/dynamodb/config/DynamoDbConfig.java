package com.pragma.plazoleta.traceability.dynamodb.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClientBuilder;

import java.net.URI;
import java.time.Duration;

@Configuration
public class DynamoDbConfig {

    private final String region;
    private final String endpoint;
    private final Duration apiCallTimeout;

    public DynamoDbConfig(@Value("${adapter.dynamodb.region}") String region,
                          @Value("${adapter.dynamodb.endpoint}") String endpoint,
                          @Value("${adapter.dynamodb.api-call-timeout}") Duration apiCallTimeout) {
        this.region = region;
        this.endpoint = endpoint;
        this.apiCallTimeout = apiCallTimeout;
    }

    @Bean
    public DynamoDbClient dynamoDbClient() {
        DynamoDbClientBuilder builder = DynamoDbClient.builder()
                .region(Region.of(region))
                .overrideConfiguration(configuration -> configuration.apiCallTimeout(apiCallTimeout));
        if (!endpoint.isBlank()) {
            builder.endpointOverride(URI.create(endpoint));
        }
        return builder.build();
    }

    @Bean
    public DynamoDbEnhancedClient dynamoDbEnhancedClient(DynamoDbClient dynamoDbClient) {
        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();
    }
}
