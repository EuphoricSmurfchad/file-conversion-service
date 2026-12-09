package com.smurfchad.file_conversion_service.db.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "outbox_event")
@NoArgsConstructor
@Getter
@Setter 
public class OutboxEvent {

    @Id
    @Column(name = "outbox_id", unique = true, nullable = false)
    private UUID outboxId;

    @Column(name = "event_id", nullable = true)
    private UUID eventId;

    @Column(name = "url", nullable = false)
    private String url;

    @Column(name = "event_status", nullable = false)
    private EventStatus eventStatus;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;
}
