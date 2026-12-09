package com.smurfchad.file_conversion_service.db.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smurfchad.file_conversion_service.db.entity.InboxEvent;

@Repository 
public interface InboxEventRepository extends JpaRepository<InboxEvent, Long> {

    boolean existsByEventId(UUID eventId);
}
