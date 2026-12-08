package com.smurfchad.file_conversion_service.handler;

import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.smurfchad.core.event.FileConversionEvent;

import com.smurfchad.file_conversion_service.service.FileConversionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@KafkaListener(topics = "file-conversion-request", groupId = "file-conversion")
@RequiredArgsConstructor
@Slf4j 
public class FileConversionRequestListener {

    private final FileConversionService fileConversionService;

    @KafkaHandler
    public void handleFileConversionEvent(FileConversionEvent fileConversionEvent) {
        log.info("----------------------------HANDLE EVENT----------------------------------");
        fileConversionService.convert(fileConversionEvent.inboxId(), fileConversionEvent.eventId(), fileConversionEvent.url());
    }

}
