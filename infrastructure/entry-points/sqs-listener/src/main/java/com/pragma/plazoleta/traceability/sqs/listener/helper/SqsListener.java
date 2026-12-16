package com.pragma.plazoleta.traceability.sqs.listener.helper;

import com.pragma.plazoleta.traceability.sqs.listener.config.SqsListenerProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

@Slf4j
@RequiredArgsConstructor
public class SqsListener implements Runnable {

    private final SqsClient sqsClient;
    private final SqsListenerProperties properties;
    private final Consumer<Message> messageProcessor;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean running;

    public void start() {
        running = true;
        executor.submit(this);
    }

    public void stop() {
        running = false;
        executor.shutdownNow();
    }

    @Override
    public void run() {
        while (running) {
            try {
                receiveMessages().forEach(this::process);
            } catch (SdkException exception) {
                waitBeforeRetrying(exception);
            }
        }
    }

    private List<Message> receiveMessages() {
        return sqsClient.receiveMessage(request -> request
                        .queueUrl(properties.queueUrl())
                        .maxNumberOfMessages(properties.maxNumberOfMessages())
                        .waitTimeSeconds(properties.waitTimeSeconds())
                        .visibilityTimeout(properties.visibilityTimeoutSeconds()))
                .messages();
    }

    private void process(Message message) {
        try {
            messageProcessor.accept(message);
            sqsClient.deleteMessage(request -> request
                    .queueUrl(properties.queueUrl())
                    .receiptHandle(message.receiptHandle()));
        } catch (RuntimeException exception) {
            log.error("Could not process message {}, it will be received again", message.messageId(), exception);
        }
    }

    private void waitBeforeRetrying(SdkException exception) {
        if (!running) {
            return;
        }
        log.warn("Could not read queue {}, retrying in {}", properties.queueUrl(), properties.retryDelay(), exception);
        try {
            Thread.sleep(properties.retryDelay());
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }
}
