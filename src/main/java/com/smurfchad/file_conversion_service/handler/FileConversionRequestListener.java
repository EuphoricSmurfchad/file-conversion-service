package com.smurfchad.file_conversion_service.handler;

import java.util.Optional;

import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.smurfchad.file_conversion_service.config.KafkaConfig;
import com.smurfchad.file_conversion_service.db.entity.EventStatus;
import com.smurfchad.file_conversion_service.event.FileConversionEvent;
import com.smurfchad.file_conversion_service.service.FileConversionRequestService;
import com.smurfchad.file_conversion_service.service.FileConversionResponseService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@KafkaListener(topics = KafkaConfig.FILE_CONVERSION_REQUEST_TOPIC, groupId = "${spring.kafka.consumer.group-id}")
@RequiredArgsConstructor
@Slf4j
public class FileConversionRequestListener {

    private final FileConversionRequestService fileConversionRequestService;
    private final FileConversionResponseService fileConversionResponseService;

    @KafkaHandler
    public void handleFileConversionEvent(FileConversionEvent fileConversionEvent) {
        log.info("Handle event");

        try {
            Optional<String> convertedUrl = fileConversionRequestService.convert(
                    fileConversionEvent.eventId(),
                    fileConversionEvent.url());

            if (convertedUrl.isEmpty()) {
                log.info("Event {} is already processed, response is not sent", fileConversionEvent.eventId());
                return;
            }

            fileConversionResponseService.send(
                    fileConversionEvent.eventId(),
                    convertedUrl.get(),
                    EventStatus.SUCCESS);
        } catch (Exception e) {
            log.error("Failed to convert file for event {}", fileConversionEvent.eventId(), e);

            fileConversionResponseService.send(
                    fileConversionEvent.eventId(),
                    fileConversionEvent.url(),
                    EventStatus.FAIL);
        }
    }

}
