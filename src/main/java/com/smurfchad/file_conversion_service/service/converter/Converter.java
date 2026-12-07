package com.smurfchad.file_conversion_service.service.converter;

import java.io.IOException;

public interface Converter {

    byte[] convert(byte[] src) throws IOException;

    boolean supports(String contentType, String fileName);

}
