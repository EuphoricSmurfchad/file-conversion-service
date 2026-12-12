package com.smurfchad.file_conversion_service.event;

import java.util.UUID;



public record FileConversionResponseEvent(
    UUID eventId,
    String url,
    boolean isDone
) {}
