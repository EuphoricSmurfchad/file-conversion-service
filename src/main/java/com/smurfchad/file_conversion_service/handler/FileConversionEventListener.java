package com.smurfchad.file_conversion_service.handler;

import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.smurfchad.core.event.FileConversionEvent;
import com.smurfchad.file_conversion_service.dto.FileConversionDto;
import com.smurfchad.file_conversion_service.service.FileConversionService;

import lombok.RequiredArgsConstructor;

@Component
@KafkaListener(topics = "file-conversion")
@RequiredArgsConstructor
public class FileConversionEventListener {

    private FileConversionService fileConversionService;

    @KafkaHandler
    public void handleFileConversionEvent(FileConversionEvent fileConversionEvent) {
        FileConversionDto fileConversionDto = new FileConversionDto(fileConversionEvent.getIdEvent(),
                fileConversionEvent.getPath());
        fileConversionService.convert(fileConversionDto);
    }

}
