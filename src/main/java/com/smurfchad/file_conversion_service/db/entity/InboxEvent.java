package com.smurfchad.file_conversion_service.db.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import lombok.Setter;

@Entity
@Table(name = "inbox_event")
@NoArgsConstructor
@Getter
@Setter
public class InboxEvent {

    @Id
    @Column(name = "id", unique = true, nullable = false)
    private UUID id;

    @Column(name = "path", nullable = false)
    private String path;

    @Column(name = "is_done")
    private Boolean isDone = false;

}
