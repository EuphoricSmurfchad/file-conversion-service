package com.smurfchad.file_conversion_service.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.smurfchad.file_conversion_service.db.entity.EventStatus;
import com.smurfchad.file_conversion_service.db.entity.OutboxEvent;
import com.smurfchad.file_conversion_service.db.repository.OutboxEventRepository;
import com.smurfchad.file_conversion_service.event.FileConversionFailEvent;
import com.smurfchad.file_conversion_service.event.FileConversionSuccessEvent;
import com.smurfchad.file_conversion_service.producer.FileConversionResponseProducer;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j 
public class FileConversionResponseService {

    private final FileConversionResponseProducer producer;
    private final OutboxEventRepository repository;

    @Transactional
    public void send(UUID eventId, String url, EventStatus eventStatus) {
        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setOutboxId(UUID.randomUUID());
        outboxEvent.setEventId(eventId);
        outboxEvent.setUrl(url);
        outboxEvent.setEventStatus(eventStatus);
        outboxEvent.setCreatedAt(LocalDateTime.now());
        repository.save(outboxEvent);
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void processOutboxEvents() {
        log.info("Scheduling method");
        List<OutboxEvent> events = repository.findUnpublishedEvents();
        if (events.isEmpty()) {
            return;
        }
        List<OutboxEvent> processedEvents = events.stream()
                .peek(event -> dispatchEvent(event))
                .peek(event -> event.setPublishedAt(LocalDateTime.now()))
                .toList();
        repository.saveAll(processedEvents);
    }

    private void dispatchEvent(OutboxEvent event) {
        if (event.getEventStatus().equals(EventStatus.SUCCESS)) {
            producer.send(new FileConversionSuccessEvent(
                    event.getOutboxId(),
                    event.getEventId(),
                    event.getUrl()));
        } else {
            producer.send(new FileConversionFailEvent(
                    event.getOutboxId(),
                    event.getEventId(),
                    event.getUrl()));
        }
    }

}
