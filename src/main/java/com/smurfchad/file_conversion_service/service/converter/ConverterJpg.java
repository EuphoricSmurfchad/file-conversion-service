package com.smurfchad.file_conversion_service.service.converter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Component;

@Component 
public class ConverterJpg implements Converter {

    @Override
    public byte[] convert(byte[] src) throws IOException {
        try (PDDocument document = new PDDocument();
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PDImageXObject image = PDImageXObject.createFromByteArray(document, src, null);
            PDPage page = new PDPage(new PDRectangle(image.getWidth(), image.getHeight()));
            document.addPage(page);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)){
                contentStream.drawImage(image, 0, 0);
            }
            document.save(outputStream);
            return outputStream.toByteArray();
        }
    }

}
