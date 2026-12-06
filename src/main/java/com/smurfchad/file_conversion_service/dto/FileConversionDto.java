package com.smurfchad.file_conversion_service.dto;

import java.util.UUID;

public record FileConversionDto(
    UUID id,
    String path
) {

}
