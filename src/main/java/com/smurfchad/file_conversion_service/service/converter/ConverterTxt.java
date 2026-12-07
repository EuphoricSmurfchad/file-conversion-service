package com.smurfchad.file_conversion_service.service.converter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.tools.TextToPDF;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component 
public class ConverterTxt implements Converter {

    @Override
    public byte[] convert(byte[] src) throws IOException {
        try (PDDocument document = new PDDocument();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                Reader reader = new InputStreamReader(new ByteArrayInputStream(src));
                InputStream fontStream = new ClassPathResource("fonts/DejaVuSans.ttf").getInputStream()) {
                TextToPDF converter = new TextToPDF();
                PDType0Font font = PDType0Font.load(document, fontStream);
                converter.setFont(font);
                converter.setFontSize(12);
                converter.createPDFFromText(document, reader);
                document.save(outputStream);
                return outputStream.toByteArray();
        }
    }

    @Override
    public boolean supports(String contentType, String fileName) {
        if (contentType != null && contentType.toLowerCase().startsWith("text/plain")) {
            return true;
        }
        return fileName != null && fileName.toLowerCase().endsWith(".txt");
    }

}
