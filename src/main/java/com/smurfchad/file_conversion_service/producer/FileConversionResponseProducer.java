package com.smurfchad.file_conversion_service.producer;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import com.smurfchad.file_conversion_service.event.FileConversionFailEvent;
import com.smurfchad.file_conversion_service.event.FileConversionSuccessEvent;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class FileConversionResponseProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topicName;

    public FileConversionResponseProducer(KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${app.kafka.topics.file-conversion-response}") String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    public CompletableFuture<SendResult<String, Object>> send(FileConversionSuccessEvent event) {
        return send(event.eventId(), event, topicName);
    }

    public CompletableFuture<SendResult<String, Object>> send(FileConversionFailEvent event) {
        return send(event.eventId(), event, topicName);
    }

    private CompletableFuture<SendResult<String, Object>> send(UUID key, Object event, String topicName) {
        String messageKey = key.toString();
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(topicName, messageKey, event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to send {} with key {} to {}",
                        event.getClass().getSimpleName(), messageKey, topicName, ex);
            } else {
                log.info("Sent {} with key {} to {}",
                        event.getClass().getSimpleName(), messageKey, topicName);
            }
        });

        return future;
    }

}
