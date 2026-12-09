package com.smurfchad.file_conversion_service.event;

import java.util.UUID;

public record FileConversionEvent(
    UUID eventId,
    String url
) {

}
