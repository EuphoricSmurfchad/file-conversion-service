package com.smurfchad.file_conversion_service.producer;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import com.smurfchad.file_conversion_service.config.KafkaConfig;
import com.smurfchad.file_conversion_service.event.FileConversionFailEvent;
import com.smurfchad.file_conversion_service.event.FileConversionSuccessEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class FileConversionResponseProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public CompletableFuture<SendResult<String, Object>> send(FileConversionSuccessEvent event) {
        return send(event.eventId(), event);
    }

    public CompletableFuture<SendResult<String, Object>> send(FileConversionFailEvent event) {
        return send(event.eventId(), event);
    }

    private CompletableFuture<SendResult<String, Object>> send(UUID key, Object event) {
        String messageKey = key.toString();
        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(KafkaConfig.FILE_CONVERSION_RESPONSE_TOPIC, messageKey, event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to send {} with key {} to {}",
                        event.getClass().getSimpleName(), messageKey, KafkaConfig.FILE_CONVERSION_RESPONSE_TOPIC, ex);
            } else {
                log.info("Sent {} with key {} to {}",
                        event.getClass().getSimpleName(), messageKey, KafkaConfig.FILE_CONVERSION_RESPONSE_TOPIC);
            }
        });

        return future;
    }

}
