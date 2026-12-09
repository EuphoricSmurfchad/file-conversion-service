package com.smurfchad.file_conversion_service.event;

import java.util.UUID;

public record FileConversionFailEvent(
    UUID outboxId,
    UUID eventId,
    String url
) {}
