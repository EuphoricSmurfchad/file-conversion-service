package com.smurfchad.file_conversion_service.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.smurfchad.file_conversion_service.db.entity.OutboxEvent;
import com.smurfchad.file_conversion_service.db.repository.OutboxEventRepository;
import com.smurfchad.file_conversion_service.producer.FileConversionResponseProducer;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class FileConversionResponseService {

    private final FileConversionResponseProducer producer;
    private final OutboxEventRepository repository;

    @Transactional
    public void send(UUID eventId, String url, boolean isSuccess){
        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setOutboxId(UUID.randomUUID());
        outboxEvent.setEventId(eventId);
        outboxEvent.setUrl(url);
        outboxEvent.setSuccess(isSuccess);
        repository.save(outboxEvent);
    }

}
