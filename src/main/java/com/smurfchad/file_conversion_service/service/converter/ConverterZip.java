package com.smurfchad.file_conversion_service.service.converter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.apache.tika.Tika;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;


@Component
public class ConverterZip implements Converter {

    private static final Set<String> ZIP_TYPES = Set.of("application/zip", "application/x-zip-compressed");
    private final List<Converter> converters;
    private final Tika tika = new Tika();

    
    public ConverterZip(@Lazy List<Converter> converters) {
        this.converters = converters;
    }

    @Override
    public byte[] convert(byte[] src) throws IOException {
        List<ZipFileItem> items = extractFiles(src);
        PDFMergerUtility merger = new PDFMergerUtility();
        ByteArrayOutputStream mergedOutput = new ByteArrayOutputStream();
        merger.setDestinationStream(mergedOutput);
        for (ZipFileItem item : items) {
            String contentType = tika.detect(item.bytes(), item.name());
            Converter converter = converters.stream()
                                        .filter(x -> x.supports(contentType))
                                        .findFirst()
                                        .orElseThrow(RuntimeException::new);
            byte[] pdfPart = converter.convert(item.bytes());
            merger.addSource(new RandomAccessReadBuffer(pdfPart));
        }
        merger.mergeDocuments(null);
        return mergedOutput.toByteArray();
    }

    @Override
    public boolean supports(String contentType) {
        return contentType != null && ZIP_TYPES.contains(contentType.toLowerCase());
    }

    private List<ZipFileItem> extractFiles(byte[] zipBytes) throws IOException {
        List<ZipFileItem> files = new ArrayList<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                files.add(new ZipFileItem(entry.getName(), zis.readAllBytes()));
                zis.closeEntry();
            }
        }
        files.sort(Comparator.comparing(ZipFileItem::name));
        return files;
    }
    
    private record ZipFileItem(String name, byte[] bytes) {
    }
}
