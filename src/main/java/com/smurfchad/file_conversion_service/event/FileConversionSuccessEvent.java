package com.smurfchad.file_conversion_service.event;

import java.util.UUID;

public record FileConversionSuccessEvent(
    UUID outboxId,
    UUID eventId,
    String url
) {}
