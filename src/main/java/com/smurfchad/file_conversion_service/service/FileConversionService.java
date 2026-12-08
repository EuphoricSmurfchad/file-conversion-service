package com.smurfchad.file_conversion_service.service;

import java.io.ByteArrayInputStream;

import java.io.InputStream;
import java.net.URI;

import java.util.List;
import java.util.UUID;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;

import com.smurfchad.file_conversion_service.db.entity.InboxEvent;
import com.smurfchad.file_conversion_service.db.repository.InboxEventRepository;
import com.smurfchad.file_conversion_service.service.converter.Converter;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileConversionService {

    private final InboxEventRepository inboxEventRepository;
    private final MinioClient minioClient;
    private final List<Converter> converters;
    private final Tika tika = new Tika();


    public void convert(UUID inboxId, UUID eventId, String url) {

        checkInbox(inboxId);

        URI uri = URI.create(url);
        String path = uri.getPath().replaceFirst("^/", "");
        String[] parts = path.split("/");
        String bucket = parts[1];
        String fileName = parts[2];
        String newFileName = fileName.replaceFirst("\\.[^.]+$", "") + ".pdf";
        byte[] fileBytes;
        try (InputStream minioStream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(fileName)
                        .build()

        )) {
            fileBytes = minioStream.readAllBytes();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        String contentType = tika.detect(fileBytes, fileName);
        byte[] fileBytesPDF;
        Converter converter = converters.stream()
                .filter(x -> x.supports(contentType))
                .findFirst()
                .orElseThrow(RuntimeException::new);
        try {
            fileBytesPDF = converter.convert(fileBytes);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        try {
            putBytesAndWriteInbox(inboxId, eventId, url, fileBytesPDF, bucket, newFileName);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }
    
    @Transactional
    private void checkInbox(UUID inboxId) {
        if (inboxEventRepository.existsById(inboxId)) {
            log.info("-------------------------EVENT {} IS ALREADY DONE----------------------------------", inboxId);
            return;
        }
    }
    
    @Transactional
    private void putBytesAndWriteInbox(UUID inboxId, UUID eventId, String url, byte[] fileBytesPDF, String bucket, String newFileName) throws Exception{
        putBytes(fileBytesPDF, bucket, newFileName);
        InboxEvent inboxEvent = new InboxEvent();
        inboxEvent.setInboxId(inboxId);
        inboxEvent.setEventId(eventId);
        inboxEvent.setUrl(url);
        inboxEventRepository.save(inboxEvent);
        log.info("------------------------EVENT {} IN INBOX TABLE----------------------------", inboxId);

    }

    private void putBytes(byte[] fileBytesPDF, String bucket, String newFileName) throws Exception {
         try (ByteArrayInputStream inputStream = new ByteArrayInputStream(fileBytesPDF)) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(newFileName)
                            .stream(inputStream, fileBytesPDF.length, -1)
                            .contentType("application/pdf")
                            .build());
        }
    }

}
